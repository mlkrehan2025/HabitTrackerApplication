package com.example.habittrackerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProgressActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);
        db = new DatabaseHelper(this);
        UiHelper.setupBottomNav(this, 1);
    }

    @Override
    protected void onResume() {
        super.onResume();

        ((TextView) findViewById(R.id.tvBestStreak))
                .setText(UiHelper.daysText(db.getOverallBestStreak()));
        ((TextView) findViewById(R.id.tvTotalCheckins))
                .setText(String.valueOf(db.getTotalCheckins()));

        UiHelper.fillWeek(this, (LinearLayout) findViewById(R.id.weekContainer),
                db.getAllCheckedDates());

        LinearLayout container = findViewById(R.id.streakContainer);
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Habit h : db.getAllHabits()) {
            View row = inflater.inflate(R.layout.item_streak, container, false);
            UiHelper.styleCategoryIcon((ImageView) row.findViewById(R.id.ivIcon), h.category);
            ((TextView) row.findViewById(R.id.tvName)).setText(h.name);
            ((TextView) row.findViewById(R.id.tvCategory)).setText(h.category);
            ((TextView) row.findViewById(R.id.tvStreak))
                    .setText(UiHelper.daysText(db.getCurrentStreak(h.id)));
            row.setOnClickListener(v -> {
                Intent i = new Intent(ProgressActivity.this, HabitDetailActivity.class);
                i.putExtra("habit_id", h.id);
                startActivity(i);
            });
            container.addView(row);
        }
    }
}