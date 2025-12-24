package com.obana.smsforwarder;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SettingsActivity extends AppCompatActivity {
    private EditText editTextToAddress;
    private EditText editTextRecipientName;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("设置");
        }

        initViews();
        loadSettings();
    }

    private void initViews() {
        editTextToAddress = findViewById(R.id.editTextToAddress);
        editTextRecipientName = findViewById(R.id.editTextRecipientName);
        sharedPreferences = getSharedPreferences("sms_settings", MODE_PRIVATE);
    }

    private void loadSettings() {
        String mailAddress = sharedPreferences.getString("mail_address", "");
        String recipientName = sharedPreferences.getString("recipient_name", "");
        editTextToAddress.setText(mailAddress);
        editTextRecipientName.setText(recipientName);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveSettings();
    }

    private void saveSettings() {
        String mailAddress = editTextToAddress.getText().toString();
        String recipientName = editTextRecipientName.getText().toString();

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("mail_address", mailAddress);
        editor.putString("recipient_name", recipientName);
        editor.apply();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

