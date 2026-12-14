package com.example.talktap;

import android.content.Context;
import android.content.SharedPreferences;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;

import java.util.Locale;

// Small helper that makes the phone speak (Android Text-To-Speech)
public class Speaker {

    private static final float[] RATES = {0.6f, 1.0f, 1.3f}; // slow, normal, fast

    private final Context context;
    private TextToSpeech tts;
    private boolean ready = false;
    private boolean failed = false;

    public Speaker(Context context) {
        this.context = context;
        tts = new TextToSpeech(context, status -> {
            if (status != TextToSpeech.SUCCESS) {
                failed = true;
                Toast.makeText(context, R.string.voice_error, Toast.LENGTH_LONG).show();
                return;
            }
            // Speak in the language chosen in the app
            Locale locale = context.getResources().getConfiguration().getLocales().get(0);
            int result = tts.setLanguage(locale);
            if (result == TextToSpeech.LANG_MISSING_DATA
                    || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                failed = true;
                Toast.makeText(context, R.string.voice_missing, Toast.LENGTH_LONG).show();
            } else {
                ready = true;
            }
        });
    }

    public void speak(String text) {
        if (!ready) {
            Toast.makeText(context, failed ? R.string.voice_missing : R.string.voice_wait,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
        tts.setSpeechRate(RATES[prefs.getInt("speed", 1)]);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "talktap");
    }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
