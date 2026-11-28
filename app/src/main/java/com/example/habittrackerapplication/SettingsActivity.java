package com.example.habittrackerapplication;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private Session session;
    private TextView tvReminderTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        session = new Session(this);
        tvReminderTime = findViewById(R.id.tvReminderTime);
        SwitchCompat swDark = findViewById(R.id.swDark);
        SwitchCompat swReminder = findViewById(R.id.swReminder);

        ((TextView) findViewById(R.id.tvProfileName)).setText(session.getName());
        ((TextView) findViewById(R.id.tvProfileEmail)).setText(session.getEmail());

        swDark.setChecked(session.isDarkMode());
        swReminder.setChecked(session.isReminderOn());
        showReminderTime();

        swDark.setOnCheckedChangeListener((b, checked) -> session.setDarkMode(checked));
        swReminder.setOnCheckedChangeListener((b, checked) -> session.setReminderOn(checked));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.rowReminderTime).setOnClickListener(v ->
                new TimePickerDialog(this, (view, hour, minute) -> {
                    session.setReminderTime(hour, minute);
                    showReminderTime();
                }, session.getReminderHour(), session.getReminderMinute(), false).show());

        findViewById(R.id.rowAbout).setOnClickListener(v ->
                Toast.makeText(this, "Habit Tracker - Small steps. Big changes.",
                        Toast.LENGTH_SHORT).show());

        findViewById(R.id.btnLogout).setOnClickListener(v -> UiHelper.showLogoutDialog(this));
    }

    private void showReminderTime() {
        int h = session.getReminderHour();
        int m = session.getReminderMinute();
        int h12 = h % 12 == 0 ? 12 : h % 12;
        tvReminderTime.setText(String.format(Locale.US, "%d:%02d %s", h12, m, h < 12 ? "AM" : "PM"));
    }
}