
package com.example.habittrackerapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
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
    private static final int DB_VERSION = 2;

    private final Session session;

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        session = new Session(context);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password_hash TEXT NOT NULL)");

        db.execSQL("CREATE TABLE habits (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "category TEXT, " +
                "frequency TEXT, " +
                "created_at TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES users(user_id))");

        db.execSQL("CREATE TABLE checkins (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "habit_id INTEGER NOT NULL, " +
                "date TEXT NOT NULL, " +
                "UNIQUE(habit_id, date), " +
                "FOREIGN KEY(habit_id) REFERENCES habits(id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS checkins");
        db.execSQL("DROP TABLE IF EXISTS habits");
        db.execSQL("DROP TABLE IF EXISTS users");

        onCreate(db);
    }

    // ---------- Account methods ----------

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format(Locale.US, "%02x", b));
            }

            return result.toString();

        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public long registerUser(String name, String email, String password) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email.toLowerCase(Locale.ROOT));
        values.put("password_hash", hashPassword(password));

        return db.insert("users", null, values);
    }

    public long loginUser(String email, String password) {

        Cursor c = getReadableDatabase().query(
                "users",
                new String[]{"user_id"},
                "email=? AND password_hash=?",
                new String[]{
                        email.toLowerCase(Locale.ROOT),
                        hashPassword(password)
                },
                null, null, null
        );

        long userId = -1;

        if (c.moveToFirst()) {
            userId = c.getLong(0);
        }

        c.close();
        return userId;
    }

    public boolean emailExists(String email) {

        long count = DatabaseUtils.queryNumEntries(
                getReadableDatabase(),
                "users",
                "email=?",
                new String[]{email.toLowerCase(Locale.ROOT)}
        );

        return count > 0;
    }

    // ---------- Date helpers ----------

    public static String format(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(c.getTime());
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

    // ---------- Current user ----------

    private long currentUserId() {
        return session.getUserId();
    }

    // ---------- Habits ----------

    public long addHabit(String name, String category, String frequency) {

        long userId = currentUserId();

        if (userId == -1) return -1;

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("name", name);
        values.put("category", category);
        values.put("frequency", frequency);
        values.put("created_at", today());

        return getWritableDatabase().insert("habits", null, values);
    }

    public void updateHabit(int id, String name, String category, String frequency) {

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("category", category);
        values.put("frequency", frequency);

        getWritableDatabase().update(
                "habits",
                values,
                "id=? AND user_id=?",
                new String[]{String.valueOf(id), String.valueOf(currentUserId())}
        );
    }

    public void deleteHabit(int id) {

        SQLiteDatabase db = getWritableDatabase();

        String[] args = {
                String.valueOf(id),
                String.valueOf(currentUserId())
        };

        db.delete("checkins",
                "habit_id=? AND habit_id IN (SELECT id FROM habits WHERE id=? AND user_id=?)",
                new String[]{String.valueOf(id), String.valueOf(id), String.valueOf(currentUserId())});

        db.delete("habits", "id=? AND user_id=?", args);
    }

    private Habit fromCursor(Cursor c) {

        return new Habit(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("category")),
                c.getString(c.getColumnIndexOrThrow("frequency")),
                c.getString(c.getColumnIndexOrThrow("created_at"))
        );
    }

    public List<Habit> getAllHabits() {

        List<Habit> list = new ArrayList<>();

        Cursor c = getReadableDatabase().query(
                "habits",
                null,
                "user_id=?",
                new String[]{String.valueOf(currentUserId())},
                null, null, "id ASC"
        );

        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }

        c.close();
        return list;
    }

    public Habit getHabit(int id) {

        Cursor c = getReadableDatabase().query(
                "habits",
                null,
                "id=? AND user_id=?",
                new String[]{String.valueOf(id), String.valueOf(currentUserId())},
                null, null, null
        );

        Habit habit = null;

        if (c.moveToFirst()) {
            habit = fromCursor(c);
        }

        c.close();
        return habit;
    }

    // ---------- Check-ins ----------

    public boolean isChecked(int habitId, String date) {

        long count = DatabaseUtils.queryNumEntries(
                getReadableDatabase(),
                "checkins",
                "habit_id=? AND date=? AND habit_id IN " +
                        "(SELECT id FROM habits WHERE user_id=?)",
                new String[]{
                        String.valueOf(habitId),
                        date,
                        String.valueOf(currentUserId())
                }
        );

        return count > 0;
    }

    public void setChecked(int habitId, String date, boolean checked) {

        if (getHabit(habitId) == null) return;

        SQLiteDatabase db = getWritableDatabase();

        if (checked) {

            ContentValues values = new ContentValues();
            values.put("habit_id", habitId);
            values.put("date", date);

            db.insertWithOnConflict(
                    "checkins", null, values,
                    SQLiteDatabase.CONFLICT_IGNORE
            );

        } else {

            db.delete(
                    "checkins",
                    "habit_id=? AND date=?",
                    new String[]{String.valueOf(habitId), date}
            );
        }
    }

    public Set<String> getCheckedDates(int habitId) {

        Set<String> dates = new HashSet<>();

        if (getHabit(habitId) == null) return dates;

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT date FROM checkins WHERE habit_id=?",
                new String[]{String.valueOf(habitId)}
        );

        while (c.moveToNext()) {
            dates.add(c.getString(0));
        }

        c.close();
        return dates;
    }

    public Set<String> getAllCheckedDates() {

        Set<String> dates = new HashSet<>();

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT DISTINCT c.date FROM checkins c " +
                        "INNER JOIN habits h ON c.habit_id=h.id " +
                        "WHERE h.user_id=?",
                new String[]{String.valueOf(currentUserId())}
        );

        while (c.moveToNext()) {
            dates.add(c.getString(0));
        }

        c.close();
        return dates;
    }

    public int getTotalCheckins() {

        return (int) DatabaseUtils.longForQuery(
                getReadableDatabase(),
                "SELECT COUNT(*) FROM checkins c " +
                        "INNER JOIN habits h ON c.habit_id=h.id " +
                        "WHERE h.user_id=?",
                new String[]{String.valueOf(currentUserId())}
        );
    }

    public int getCheckedCountOn(String date) {

        return (int) DatabaseUtils.longForQuery(
                getReadableDatabase(),
                "SELECT COUNT(*) FROM checkins c " +
                        "INNER JOIN habits h ON c.habit_id=h.id " +
                        "WHERE h.user_id=? AND c.date=?",
                new String[]{String.valueOf(currentUserId()), date}
        );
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
        String previous = null;

        for (String date : sorted) {

            if (previous != null && isNextDay(previous, date)) {
                run++;
            } else {
                run = 1;
            }

            best = Math.max(best, run);
            previous = date;
        }

        return best;
    }

    public int getOverallBestStreak() {

        int best = 0;

        for (Habit habit : getAllHabits()) {
            best = Math.max(best, getBestStreak(habit.id));
        }

        return best;
    }

    private boolean isNextDay(String first, String second) {

        Calendar c = parse(first);
        c.add(Calendar.DAY_OF_YEAR, 1);

        return format(c).equals(second);
    }
    public String getUserName(long userId) {
        Cursor c = getReadableDatabase().query(
                "users",
                new String[]{"name"},
                "user_id=?",
                new String[]{String.valueOf(userId)},
                null, null, null
        );

        String name = "User";

        if (c.moveToFirst()) {
            name = c.getString(0);
        }

        c.close();
        return name;
    }
}
