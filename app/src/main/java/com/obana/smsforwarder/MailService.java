package com.obana.smsforwarder;


import android.app.IntentService;
import android.content.Intent;
import android.os.Bundle;
import android.os.ResultReceiver;

public class MailService extends IntentService {
    public static final String ACTION_SEND_MAIL = "com.example.action.SEND_MAIL";
    public static final String EXTRA_RECIPIENT = "recipient";
    public static final String EXTRA_SUBJECT = "subject";
    public static final String EXTRA_BODY = "body";
    public static final String EXTRA_SMTP_HOST = "smtp_host";
    public static final String EXTRA_SMTP_PORT = "smtp_port";
    public static final String EXTRA_USERNAME = "username";
    public static final String EXTRA_PASSWORD = "password";
    public static final String EXTRA_USE_SSL = "use_ssl";
    public static final String EXTRA_RESULT_RECEIVER = "result_receiver";

    public MailService() {
        super("MailService");
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        if (intent != null && ACTION_SEND_MAIL.equals(intent.getAction())) {
            Bundle extras = intent.getExtras();
            ResultReceiver receiver = extras.getParcelable(EXTRA_RESULT_RECEIVER);

            String recipient = extras.getString(EXTRA_RECIPIENT);
            String subject = extras.getString(EXTRA_SUBJECT);
            String body = extras.getString(EXTRA_BODY);
            String smtpHost = extras.getString(EXTRA_SMTP_HOST);
            int smtpPort = extras.getInt(EXTRA_SMTP_PORT);
            String username = extras.getString(EXTRA_USERNAME);
            String password = extras.getString(EXTRA_PASSWORD);
            boolean useSSL = extras.getBoolean(EXTRA_USE_SSL, false);

            MailSender sender = new MailSender(smtpHost, smtpPort, username, password, useSSL);
            boolean result = sender.sendMail(recipient, subject, body);

            Bundle resultBundle = new Bundle();
            resultBundle.putBoolean("result", result);

            if (receiver != null) {
                receiver.send(result ? 1 : 0, resultBundle);
            }
        }
    }
}
