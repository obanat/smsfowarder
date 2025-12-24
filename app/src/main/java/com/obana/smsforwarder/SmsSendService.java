package com.obana.smsforwarder;

import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;

public class SmsSendService extends android.app.Service {
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
