package com.example.habittrackerapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "habits.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE habits (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, category TEXT, frequency TEXT, created_at TEXT)");
        db.execSQL("CREATE TABLE checkins (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "habit_id INTEGER NOT NULL, date TEXT NOT NULL, UNIQUE(habit_id, date))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS checkins");
        db.execSQL("DROP TABLE IF EXISTS habits");
        onCreate(db);
    }

    // ---------- Date helpers ----------
    public static String format(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public static String today() {
        return format(Calendar.getInstance());
    }

    public static Calendar parse(String s) {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(s));
        } catch (ParseException ignored) {
        }
        return c;
    }

    // ---------- Habits ----------
    public long addHabit(String name, String category, String frequency) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("frequency", frequency);
        v.put("created_at", today());
        return getWritableDatabase().insert("habits", null, v);
    }

    public void updateHabit(int id, String name, String category, String frequency) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("category", category);
        v.put("frequency", frequency);
        getWritableDatabase().update("habits", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteHabit(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String[] arg = new String[]{String.valueOf(id)};
        db.delete("checkins", "habit_id=?", arg);
        db.delete("habits", "id=?", arg);
    }

    private Habit fromCursor(Cursor c) {
        return new Habit(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("category")),
                c.getString(c.getColumnIndexOrThrow("frequency")),
                c.getString(c.getColumnIndexOrThrow("created_at")));
    }

    public List<Habit> getAllHabits() {
        List<Habit> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query("habits", null, null, null, null, null, "id ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    public Habit getHabit(int id) {
        Cursor c = getReadableDatabase().query("habits", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Habit h = null;
        if (c.moveToFirst()) {
            h = fromCursor(c);
        }
        c.close();
        return h;
    }

    // ---------- Check-ins ----------
    public boolean isChecked(int habitId, String date) {
        long n = DatabaseUtils.queryNumEntries(getReadableDatabase(), "checkins",
                "habit_id=? AND date=?", new String[]{String.valueOf(habitId), date});
        return n > 0;
    }

    public void setChecked(int habitId, String date, boolean checked) {
        SQLiteDatabase db = getWritableDatabase();
        if (checked) {
            ContentValues v = new ContentValues();
            v.put("habit_id", habitId);
            v.put("date", date);
            db.insertWithOnConflict("checkins", null, v, SQLiteDatabase.CONFLICT_IGNORE);
        } else {
            db.delete("checkins", "habit_id=? AND date=?",
                    new String[]{String.valueOf(habitId), date});
        }
    }

    public Set<String> getCheckedDates(int habitId) {
        Set<String> set = new HashSet<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT date FROM checkins WHERE habit_id=?", new String[]{String.valueOf(habitId)});
        while (c.moveToNext()) {
            set.add(c.getString(0));
        }
        c.close();
        return set;
    }

    public Set<String> getAllCheckedDates() {
        Set<String> set = new HashSet<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT DISTINCT date FROM checkins", null);
        while (c.moveToNext()) {
            set.add(c.getString(0));
        }
        c.close();
        return set;
    }

    public int getTotalCheckins() {
        return (int) DatabaseUtils.queryNumEntries(getReadableDatabase(), "checkins");
    }

    public int getCheckedCountOn(String date) {
        return (int) DatabaseUtils.queryNumEntries(getReadableDatabase(), "checkins",
                "date=?", new String[]{date});
    }

    // ---------- Streaks ----------
    public int getCurrentStreak(int habitId) {
        Set<String> dates = getCheckedDates(habitId);
        Calendar c = Calendar.getInstance();
        if (!dates.contains(format(c))) {
            c.add(Calendar.DAY_OF_YEAR, -1);
        }
        int streak = 0;
        while (dates.contains(format(c))) {
            streak++;
            c.add(Calendar.DAY_OF_YEAR, -1);
        }
        return streak;
    }

    public int getBestStreak(int habitId) {
        List<String> sorted = new ArrayList<>(getCheckedDates(habitId));
        Collections.sort(sorted);
        int best = 0;
        int run = 0;
        String prev = null;
        for (String d : sorted) {
            if (prev != null && isNextDay(prev, d)) {
                run++;
            } else {
                run = 1;
            }
            best = Math.max(best, run);
            prev = d;
        }
        return best;
    }

    public int getOverallBestStreak() {
        int best = 0;
        for (Habit h : getAllHabits()) {
            best = Math.max(best, getBestStreak(h.id));
        }
        return best;
    }

    private boolean isNextDay(String a, String b) {
        Calendar c = parse(a);
        c.add(Calendar.DAY_OF_YEAR, 1);
        return format(c).equals(b);
    }
}