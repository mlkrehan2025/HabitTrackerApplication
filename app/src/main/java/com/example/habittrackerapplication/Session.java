package com.example.habittrackerapplication;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.MessageDigest;

public class Session {

    private static final String PREFS = "HabitPrefs";
    private final SharedPreferences prefs;

    public Session(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- Account ----------
    public void saveAccount(String name, String email, String password) {
        prefs.edit()
                .putString("name", name)
                .putString("email", email)
                .putString("password_hash", hash(password))
                .apply();
    }

    public boolean hasAccount() {
        return prefs.contains("email");
    }

    public boolean checkCredentials(String email, String password) {
        String savedEmail = prefs.getString("email", null);
        String savedHash = prefs.getString("password_hash", null);
        return savedEmail != null && savedHash != null
                && savedEmail.equalsIgnoreCase(email)
                && savedHash.equals(hash(password));
    }

    public String getName() {
        return prefs.getString("name", "User");
    }

    public String getEmail() {
        return prefs.getString("email", "");
    }

    // ---------- Login session ----------
    public void setLoggedIn(boolean value) {
        prefs.edit().putBoolean("logged_in", value).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean("logged_in", false) && hasAccount();
    }

    public void logout() {
        setLoggedIn(false);
    }

    // ---------- Settings ----------
    public boolean isDarkMode() {
        return prefs.getBoolean("dark_mode", false);
    }

    public void setDarkMode(boolean v) {
        prefs.edit().putBoolean("dark_mode", v).apply();
    }

    public boolean isReminderOn() {
        return prefs.getBoolean("reminder_on", true);
    }

    public void setReminderOn(boolean v) {
        prefs.edit().putBoolean("reminder_on", v).apply();
    }

    public int getReminderHour() {
        return prefs.getInt("reminder_hour", 8);
    }

    public int getReminderMinute() {
        return prefs.getInt("reminder_minute", 0);
    }

    public void setReminderTime(int hour, int minute) {
        prefs.edit().putInt("reminder_hour", hour).putInt("reminder_minute", minute).apply();
    }

    private String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return input;
        }
    }
}