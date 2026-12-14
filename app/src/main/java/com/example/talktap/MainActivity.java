package com.example.talktap;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnTalk = findViewById(R.id.btnTalk);
        Button btnEmergency = findViewById(R.id.btnEmergency);
        Button btnPhrases = findViewById(R.id.btnPhrases);
        Button btnSettings = findViewById(R.id.btnSettings);

        // Explicit intents
        btnTalk.setOnClickListener(v ->
                startActivity(new Intent(this, PhrasesActivity.class)));
        btnEmergency.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));
        btnPhrases.setOnClickListener(v ->
                startActivity(new Intent(this, AddPhraseActivity.class)));
        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
    }
}
