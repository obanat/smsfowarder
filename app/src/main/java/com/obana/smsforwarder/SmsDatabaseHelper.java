
package com.obana.smsforwarder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.provider.Telephony;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class SmsDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "sms.db";
    private static final int DATABASE_VERSION = 1;
    public static final Uri SMS_URI = Uri.parse("content://sms/inbox");
    private static SmsDatabaseHelper instance;

    private Context mContext;

    public static synchronized SmsDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new SmsDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private SmsDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        mContext = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS messages (_id INTEGER PRIMARY KEY AUTOINCREMENT, address TEXT, body TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS messages");
        onCreate(db);
    }

    public List<SmsMessageModel> getAllMessages() {
        List<SmsMessageModel> messages = new ArrayList<>();
        /*SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("messages", null, null, null, null, null, "_id DESC");
        Log.i("AAA", "msg count=" + cursor.getCount());
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndex("_id"));
                String address = cursor.getString(cursor.getColumnIndex("address"));
                String body = cursor.getString(cursor.getColumnIndex("body"));
                messages.add(new SmsMessageModel(id, address, body,date));
            } while (cursor.moveToNext());
        }
        cursor.close();*/


        Uri uri = Telephony.Sms.CONTENT_URI;
        String[] projection = new String[]{
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
        };
        Cursor cursor;
        cursor = mContext.getContentResolver().query(uri, projection, null, null, Telephony.Sms.DATE + " DESC");
        int countLimitation = 0;
        if (cursor != null && cursor.moveToFirst()) {
            Log.i("AAA", "msg count=" + cursor.getCount());
            do {
                //int id = cursor.getInt(cursor.getColumnIndexOrThrow(Telephony.Sms._ID));
                String address = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS));
                String body = cursor.getString(cursor.getColumnIndexOrThrow(Telephony.Sms.BODY));
                long date = cursor.getLong(cursor.getColumnIndexOrThrow(Telephony.Sms.DATE));
                messages.add(new SmsMessageModel(0, address, body,date));
                countLimitation++;
            } while (cursor.moveToNext() && countLimitation < 100);
            cursor.close();
        }

        return messages;
    }

    public void insertMessage(String address, String body) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("address", address);
        values.put("body", body);
        db.insert("messages", null, values);
    }
}
