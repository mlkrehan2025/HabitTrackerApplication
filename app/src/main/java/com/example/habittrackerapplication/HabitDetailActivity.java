package com.example.habittrackerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HabitDetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private int habitId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_detail);

        db = new DatabaseHelper(this);
        habitId = getIntent().getIntExtra("habit_id", -1);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.tvViewHistory).setOnClickListener(v -> {
            Intent i = new Intent(this, HabitHistoryActivity.class);
            i.putExtra("habit_id", habitId);
            startActivity(i);
        });

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, AddHabitActivity.class);
            i.putExtra("habit_id", habitId);
            startActivity(i);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            db.deleteHabit(habitId);
            Toast.makeText(this, "Habit deleted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Habit h = db.getHabit(habitId);
        if (h == null) {
            finish();
            return;
        }
        UiHelper.styleCategoryIcon((ImageView) findViewById(R.id.ivHabitIcon), h.category);
        ((TextView) findViewById(R.id.tvName)).setText(h.name);
        ((TextView) findViewById(R.id.tvCategory)).setText(h.category);
        ((TextView) findViewById(R.id.tvCurrentStreak))
                .setText(UiHelper.daysText(db.getCurrentStreak(h.id)));
        ((TextView) findViewById(R.id.tvBestStreak))
                .setText(UiHelper.daysText(db.getBestStreak(h.id)));
        UiHelper.fillWeek(this, (LinearLayout) findViewById(R.id.weekContainer),
                db.getCheckedDates(h.id));
    }
}