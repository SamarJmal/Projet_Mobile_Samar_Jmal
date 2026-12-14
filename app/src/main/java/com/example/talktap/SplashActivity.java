package com.example.talktap;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class SplashActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private int progress = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Fills the bar by 2% every 40 ms (about 2 seconds in total)
    private final Runnable step = new Runnable() {
        @Override
        public void run() {
            progress += 2;
            progressBar.setProgress(progress);
            if (progress < 100) {
                handler.postDelayed(this, 40);
            } else {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (AppCompatDelegate.getApplicationLocales().isEmpty()) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"));
        }

        setContentView(R.layout.activity_splash);
        progressBar = findViewById(R.id.progressBar);
        handler.post(step);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(step);
    }
}
