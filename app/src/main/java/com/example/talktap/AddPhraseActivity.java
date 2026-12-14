package com.example.talktap;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;

public class AddPhraseActivity extends AppCompatActivity {

    private DBHelper db;
    private ListView listView;
    private EditText edtEmoji, edtEn, edtFr, edtAr;
    private Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_phrase);

        db = new DBHelper(this);
        listView = findViewById(R.id.listPhrases);
        edtEmoji = findViewById(R.id.edtEmoji);
        edtEn = findViewById(R.id.edtEn);
        edtFr = findViewById(R.id.edtFr);
        edtAr = findViewById(R.id.edtAr);
        TextView txtEmpty = findViewById(R.id.txtEmpty);
        Button btnTranslate = findViewById(R.id.btnTranslate);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnBack = findViewById(R.id.btnBack);

        listView.setEmptyView(txtEmpty);

        btnTranslate.setOnClickListener(v -> translateMissing());
        btnAdd.setOnClickListener(v -> addPhrase());

        // Tap a phrase = ask to delete it
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Cursor row = (Cursor) parent.getItemAtPosition(position);
            confirmDelete(id, DBHelper.pickText(row, AppLang.current()));
        });

        btnBack.setOnClickListener(v -> finish());

        loadPhrases();
    }

    // ---------- Add ----------
    private void addPhrase() {
        String en = textOf("en");
        String fr = textOf("fr");
        String ar = textOf("ar");

        if (en.isEmpty() && fr.isEmpty() && ar.isEmpty()) {
            Toast.makeText(this, R.string.enter_phrase, Toast.LENGTH_SHORT).show();
            return;
        }

        db.addPhrase(edtEmoji.getText().toString().trim(), en, fr, ar);

        edtEmoji.setText("");
        edtEn.setText("");
        edtFr.setText("");
        edtAr.setText("");
        loadPhrases();
    }

    // ---------- Automatic translation (ML Kit, runs on the phone) ----------
    // Takes the phrase typed in one language and fills the EMPTY fields of the others
    private void translateMissing() {
        // Source = the field of the app language if filled, otherwise the first filled one
        String[] order = {AppLang.current(), "en", "fr", "ar"};
        String source = null;
        for (String lang : order) {
            if (!textOf(lang).isEmpty()) {
                source = lang;
                break;
            }
        }
        if (source == null) {
            Toast.makeText(this, R.string.enter_phrase, Toast.LENGTH_SHORT).show();
            return;
        }

        String sourceText = textOf(source);
        String[] languages = {"en", "fr", "ar"};
        boolean started = false;

        for (String target : languages) {
            if (!target.equals(source) && textOf(target).isEmpty()) {
                translate(source, target, sourceText, fieldFor(target));
                started = true;
            }
        }

        if (started) {
            Toast.makeText(this, R.string.translating, Toast.LENGTH_LONG).show();
        }
    }

    private void translate(String from, String to, String text, EditText targetField) {
        TranslatorOptions options = new TranslatorOptions.Builder()
                .setSourceLanguage(mlCode(from))
                .setTargetLanguage(mlCode(to))
                .build();
        final Translator translator = Translation.getClient(options);

        // The language model (about 30 MB) is downloaded the first time only
        DownloadConditions conditions = new DownloadConditions.Builder().build();

        translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener(unused ->
                        translator.translate(text)
                                .addOnSuccessListener(result -> {
                                    targetField.setText(result);
                                    translator.close();
                                })
                                .addOnFailureListener(e -> {
                                    translationFailed();
                                    translator.close();
                                }))
                .addOnFailureListener(e -> {
                    translationFailed();
                    translator.close();
                });
    }

    private void translationFailed() {
        Toast.makeText(this, R.string.translate_failed, Toast.LENGTH_LONG).show();
    }

    private String mlCode(String lang) {
        if (lang.equals("fr")) return TranslateLanguage.FRENCH;
        if (lang.equals("ar")) return TranslateLanguage.ARABIC;
        return TranslateLanguage.ENGLISH;
    }

    private EditText fieldFor(String lang) {
        if (lang.equals("fr")) return edtFr;
        if (lang.equals("ar")) return edtAr;
        return edtEn;
    }

    private String textOf(String lang) {
        return fieldFor(lang).getText().toString().trim();
    }

    // ---------- List ----------
    private void confirmDelete(long id, String text) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_msg, text))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    db.deletePhrase(id);
                    loadPhrases();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void loadPhrases() {
        if (cursor != null) cursor.close();
        cursor = db.getAllPhrases();

        String[] from = {"emoji", "text_en"};
        int[] to = {R.id.txtEmoji, R.id.txtText};
        SimpleCursorAdapter adapter =
                new SimpleCursorAdapter(this, R.layout.row_phrase, cursor, from, to, 0);

        // Show each phrase in the language of the app
        final String lang = AppLang.current();
        adapter.setViewBinder((view, c, columnIndex) -> {
            if (view.getId() == R.id.txtText) {
                ((TextView) view).setText(DBHelper.pickText(c, lang));
                return true;
            }
            return false;
        });

        listView.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null) cursor.close();
    }
}
