package com.example.talktap;

import android.database.Cursor;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.widget.Button;
import android.widget.GridLayout;

import androidx.appcompat.app.AppCompatActivity;

public class PhrasesActivity extends AppCompatActivity {

    // Built-in phrases: one emoji + one text (translated in strings.xml)
    private final String[] emojis = {"💧", "🍴", "🚻", "🆘", "🤕", "😴",
            "👍", "👎", "🙏", "🏠", "👪", "👋"};
    private final int[] texts = {R.string.p_thirsty, R.string.p_hungry, R.string.p_bathroom,
            R.string.p_help, R.string.p_pain, R.string.p_tired,
            R.string.p_yes, R.string.p_no, R.string.p_thanks,
            R.string.p_home, R.string.p_family, R.string.p_hello};

    private Speaker speaker;
    private GridLayout grid;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phrases);

        speaker = new Speaker(this);
        db = new DBHelper(this);
        grid = findViewById(R.id.grid);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    // Reload every time the screen is shown (the user may have added phrases)
    @Override
    protected void onResume() {
        super.onResume();
        loadPhrases();
    }

    private void loadPhrases() {
        grid.removeAllViews();

        for (int i = 0; i < emojis.length; i++) {
            addPhraseButton(emojis[i], getString(texts[i]));
        }

        // Phrases added by the user (from the database)
        String lang = AppLang.current();
        Cursor c = db.getAllPhrases();
        while (c.moveToNext()) {
            String emoji = c.getString(c.getColumnIndexOrThrow("emoji"));
            String text = DBHelper.pickText(c, lang); // text in the app language
            if (!text.isEmpty()) {
                addPhraseButton(emoji == null ? "" : emoji, text);
            }
        }
        c.close();
    }

    private void addPhraseButton(String emoji, String text) {
        Button b = (Button) getLayoutInflater().inflate(R.layout.item_phrase, grid, false);

        String icon = emoji.isEmpty() ? "💬" : emoji;
        SpannableString label = new SpannableString(icon + "\n" + text);
        label.setSpan(new RelativeSizeSpan(1.8f), 0, icon.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // big emoji
        b.setText(label);

        b.setOnClickListener(v -> speaker.speak(text)); // the phone says the phrase
        grid.addView(b);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        speaker.shutdown();
    }
}
