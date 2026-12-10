
package com.example.habittrackerapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class Session {

    private static final String PREFS = "HabitPrefs";

    private static final String KEY_USER_ID = "active_user_id";
    private static final String KEY_NAME = "active_name";
    private static final String KEY_EMAIL = "active_email";

    private final SharedPreferences prefs;

    public Session(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- Active account ----------

    public void setLoggedIn(long userId, String name, String email) {

        prefs.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putBoolean("logged_in", true)
                .apply();
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "User");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("logged_in", false)
                && getUserId() != -1;
    }

    public void setLoggedIn(boolean value) {
        prefs.edit().putBoolean("logged_in", value).apply();
    }

    public void logout() {

        prefs.edit()
                .putBoolean("logged_in", false)
                .remove(KEY_USER_ID)
                .remove(KEY_NAME)
                .remove(KEY_EMAIL)
                .apply();
    }

    // ---------- Settings ----------

    public boolean isDarkMode() {
        return prefs.getBoolean("dark_mode", false);
    }

    public void setDarkMode(boolean value) {
        prefs.edit().putBoolean("dark_mode", value).apply();
    }

    public boolean isReminderOn() {
        return prefs.getBoolean("reminder_on", true);
    }

    public void setReminderOn(boolean value) {
        prefs.edit().putBoolean("reminder_on", value).apply();
    }

    public int getReminderHour() {
        return prefs.getInt("reminder_hour", 8);
    }

    public int getReminderMinute() {
        return prefs.getInt("reminder_minute", 0);
    }

    public void setReminderTime(int hour, int minute) {

        prefs.edit()
                .putInt("reminder_hour", hour)
                .putInt("reminder_minute", minute)
                .apply();
    }
}
