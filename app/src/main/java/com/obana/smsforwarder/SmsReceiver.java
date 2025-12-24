
package com.obana.smsforwarder;

import static android.content.Context.MODE_PRIVATE;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.SmsMessage;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus != null) {
                for (Object pdu : pdus) {
                    SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
                    String senderNumber = smsMessage.getDisplayOriginatingAddress();
                    String messageBody = smsMessage.getMessageBody();

                    ContentValues values = new ContentValues();
                    values.put("address", senderNumber);
                    values.put("body", messageBody);
                    context.getContentResolver().insert(SmsDatabaseHelper.SMS_URI, values);

                    // 显示通知
                    showNotification(context, senderNumber, messageBody);

                    //发送邮件
                    SharedPreferences sharedPreferences;
                    sharedPreferences = context.getSharedPreferences("sms_settings", MODE_PRIVATE);
                    String mailAddress = sharedPreferences.getString("mail_address", "");
                    if (TextUtils.isEmpty(mailAddress)) {
                        Toast.makeText(context,"请检查邮箱设置",Toast.LENGTH_LONG).show();

                    } else {
                        executeSendMail(mailAddress, senderNumber, messageBody);
                    }

                    Log.i(TAG, "Received SMS from: " + senderNumber + ", Body: " + messageBody);
                }
            }
        }



    }


    private void executeSendMail(String to, String titile,String text) {
        new Thread(() -> {
            try {
                MailSender sender = new MailSender();
                String title = "SMSF:" + titile;

                sender.sendMail(to,title,text);
            } catch (Exception e) {
                Log.e("AAA", "send mail failed e=" + e.getMessage());
            }
        }).start();
    }

    private void showNotification(Context context, String sender, String message) {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        NotificationChannel channel = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = new NotificationChannel(
                    "SMS_CHANNEL",
                    "SMS_FWD",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.enableLights(true);
            channel.setLightColor(Color.RED);
            channel.enableVibration(true);
            channel.setShowBadge(true);
            channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);
        }

        notificationManager.createNotificationChannel(channel);


        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "SMS_CHANNEL")
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setContentTitle("新短信来自: " + sender)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setLights(Color.RED, 1000, 1000) // 点亮屏幕
                .setDefaults(NotificationCompat.DEFAULT_ALL) // 发出通知音
                .setAutoCancel(true);

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        notificationManager.notify(1234, builder.build());
    }
}
