
package com.example.habittrackerapplication;

import android.os.Bundle;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HabitHistoryActivity extends AppCompatActivity {

    private TextView tv7Days, tv30Days, tvMonth;
    private GridLayout grid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        tv7Days = findViewById(R.id.tv7Days);
        tv30Days = findViewById(R.id.tv30Days);
        tvMonth = findViewById(R.id.tvMonth);
        grid = findViewById(R.id.gridCalendar);
    }
}
