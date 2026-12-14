package com.example.talktap;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class SettingsActivity extends AppCompatActivity {

    private RadioGroup rgLanguage, rgSpeed;
    private EditText edtName, edtPhone, edtAmbulance;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        rgLanguage = findViewById(R.id.rgLanguage);
        rgSpeed = findViewById(R.id.rgSpeed);
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        edtAmbulance = findViewById(R.id.edtAmbulance);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnBack = findViewById(R.id.btnBack);

        // Show the saved values
        String lang = currentLanguage();
        rgLanguage.check(lang.equals("fr") ? R.id.rbFr : (lang.equals("ar") ? R.id.rbAr : R.id.rbEn));

        int speed = prefs.getInt("speed", 1);
        rgSpeed.check(speed == 0 ? R.id.rbSlow : (speed == 2 ? R.id.rbFast : R.id.rbNormal));

        edtName.setText(prefs.getString("trusted_name", ""));
        edtPhone.setText(prefs.getString("trusted_phone", ""));
        edtAmbulance.setText(prefs.getString("ambulance", "190"));

        btnSave.setOnClickListener(v -> save());
        btnBack.setOnClickListener(v -> finish());
    }

    private void save() {
        int checkedSpeed = rgSpeed.getCheckedRadioButtonId();
        int speed = checkedSpeed == R.id.rbSlow ? 0 : (checkedSpeed == R.id.rbFast ? 2 : 1);

        String ambulance = edtAmbulance.getText().toString().trim();
        if (ambulance.isEmpty()) ambulance = "190";

        prefs.edit()
                .putInt("speed", speed)
                .putString("trusted_name", edtName.getText().toString().trim())
                .putString("trusted_phone", edtPhone.getText().toString().trim())
                .putString("ambulance", ambulance)
                .apply();

        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();

        // Change the language (AppCompat saves it and refreshes the screen)
        int checkedLang = rgLanguage.getCheckedRadioButtonId();
        String newLang = checkedLang == R.id.rbFr ? "fr" : (checkedLang == R.id.rbAr ? "ar" : "en");
        if (!newLang.equals(currentLanguage())) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(newLang));
        }
    }

    private String currentLanguage() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty() || locales.get(0) == null) return "en";
        String code = locales.get(0).getLanguage();
        return (code.equals("fr") || code.equals("ar")) ? code : "en";
    }
}
