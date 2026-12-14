package com.example.talktap;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// Stores the phrases added by the user, in English, French and Arabic
public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "talktap.db";
    private static final int DB_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // "_id" is required by SimpleCursorAdapter
        db.execSQL("CREATE TABLE phrases (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "emoji TEXT, " +
                "text_en TEXT, " +
                "text_fr TEXT, " +
                "text_ar TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Version 1 had a single "text" column: keep those phrases as English
            db.execSQL("ALTER TABLE phrases RENAME TO phrases_old");
            onCreate(db);
            db.execSQL("INSERT INTO phrases(emoji, text_en) SELECT emoji, text FROM phrases_old");
            db.execSQL("DROP TABLE phrases_old");
        }
    }

    public void addPhrase(String emoji, String en, String fr, String ar) {
        getWritableDatabase().execSQL(
                "INSERT INTO phrases(emoji, text_en, text_fr, text_ar) VALUES(?, ?, ?, ?)",
                new Object[]{emoji, en, fr, ar});
    }

    public Cursor getAllPhrases() {
        return getReadableDatabase().rawQuery("SELECT * FROM phrases ORDER BY _id", null);
    }

    public void deletePhrase(long id) {
        getWritableDatabase().execSQL("DELETE FROM phrases WHERE _id = ?", new Object[]{id});
    }

    // Text of the current row in the wanted language ("en", "fr" or "ar").
    // If that language is empty, the first language that has a text is used.
    public static String pickText(Cursor c, String lang) {
        String text = c.getString(c.getColumnIndexOrThrow("text_" + lang));
        if (text != null && !text.isEmpty()) return text;

        String[] all = {"en", "fr", "ar"};
        for (String l : all) {
            String t = c.getString(c.getColumnIndexOrThrow("text_" + l));
            if (t != null && !t.isEmpty()) return t;
        }
        return "";
    }
}
