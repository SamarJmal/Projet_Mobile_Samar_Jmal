package com.example.talktap;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private Speaker speaker;
    private TextView txtContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        speaker = new Speaker(this);
        txtContact = findViewById(R.id.txtContact);

        Button btnAmbulance = findViewById(R.id.btnAmbulance);
        Button btnTrusted = findViewById(R.id.btnTrusted);
        Button btnSms = findViewById(R.id.btnSms);
        Button btnVoice = findViewById(R.id.btnVoice);
        Button btnBack = findViewById(R.id.btnBack);

        // Implicit intent: opens the phone's dialer with the ambulance number
        btnAmbulance.setOnClickListener(v -> dial(prefs.getString("ambulance", "190")));

        // Implicit intent: dialer with the trusted person's number
        btnTrusted.setOnClickListener(v -> {
            String phone = prefs.getString("trusted_phone", "");
            if (phone.isEmpty()) {
                askToAddContact();
            } else {
                dial(phone);
            }
        });

        // Implicit intent: SMS app with a ready "I need help" message
        btnSms.setOnClickListener(v -> {
            String phone = prefs.getString("trusted_phone", "");
            if (phone.isEmpty()) {
                askToAddContact();
            } else {
                sendHelpSms(phone);
            }
        });

        // The phone shouts for help out loud
        btnVoice.setOnClickListener(v -> speaker.speak(getString(R.string.shout_text)));

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        String name = prefs.getString("trusted_name", "");
        String phone = prefs.getString("trusted_phone", "");
        if (phone.isEmpty()) {
            txtContact.setText(R.string.no_contact_saved);
        } else {
            txtContact.setText(getString(R.string.contact_info, name, phone));
        }
    }

    private void dial(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number)));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void sendHelpSms(String phone) {
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(phone)));
        intent.putExtra("sms_body", getString(R.string.help_sms));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app, Toast.LENGTH_SHORT).show();
        }
    }

    // No trusted person saved yet: explain and open the settings (explicit intent)
    private void askToAddContact() {
        Toast.makeText(this, R.string.no_contact, Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, SettingsActivity.class));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        speaker.shutdown();
    }
}
