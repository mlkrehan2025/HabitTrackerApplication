package com.example.habittrackerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private static final String[][] QUOTES = {
            {"Small steps every day lead to big results.", "Unknown"},
            {"The future depends on what you do today.", "Mahatma Gandhi"},
            {"We are what we repeatedly do.", "Will Durant"},
            {"Don't watch the clock; do what it does. Keep going.", "Sam Levenson"}
    };
    private LinearLayout habitContainer;
    private TextView tvEmpty, tvProgressText, tvGreeting, tvDate, tvQuote, tvQuoteAuthor;
    private ProgressBar progressToday;
    private int totalHabits = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        habitContainer = findViewById(R.id.habitContainer);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvDate = findViewById(R.id.tvDate);
        tvQuote = findViewById(R.id.tvQuote);
        tvQuoteAuthor = findViewById(R.id.tvQuoteAuthor);
        progressToday = findViewById(R.id.progressToday);


    }


    }
