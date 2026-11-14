package com.example.habittrackerapplication;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.se.omapi.Session;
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


        tvReminderTime = findViewById(R.id.tvReminderTime);

    }
}