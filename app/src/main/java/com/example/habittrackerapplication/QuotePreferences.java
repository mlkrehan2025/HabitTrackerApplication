package com.example.habittrackerapplication;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class QuotePreferences {

    private static final String PREF_NAME = "DailyQuotePrefs";

    private static final String KEY_QUOTE = "quote";
    private static final String KEY_AUTHOR = "author";
    private static final String KEY_DATE = "date";

    private final SharedPreferences preferences;

    public QuotePreferences(Context context) {

        preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }

    public String getTodayDate() {

        return new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date());
    }

    public void saveQuote(String quote, String author) {

        preferences.edit()
                .putString(KEY_QUOTE, quote)
                .putString(KEY_AUTHOR, author)
                .putString(KEY_DATE, getTodayDate())
                .apply();
    }

    public String getQuote() {
        return preferences.getString(KEY_QUOTE, null);
    }

    public String getAuthor() {
        return preferences.getString(KEY_AUTHOR, null);
    }

    public boolean hasQuoteForToday() {

        String savedDate = preferences.getString(KEY_DATE, "");

        return getTodayDate().equals(savedDate)
                && getQuote() != null
                && getAuthor() != null;
    }
}
