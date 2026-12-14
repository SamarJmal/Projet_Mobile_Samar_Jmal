package com.example.talktap;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

// Tells which language the app is using right now: "en", "fr" or "ar"
public class AppLang {

    public static String current() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty() || locales.get(0) == null) return "en";
        String code = locales.get(0).getLanguage();
        return (code.equals("fr") || code.equals("ar")) ? code : "en";
    }
}
