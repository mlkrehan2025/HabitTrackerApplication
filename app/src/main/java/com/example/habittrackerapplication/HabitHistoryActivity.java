package com.example.habittrackerapplication;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Set;

public class HabitHistoryActivity extends AppCompatActivity {

    private TextView tv7Days, tv30Days, tvMonth;
    private TextView tvName, tvCategory;
    private GridLayout grid;

    private ImageView ivBack, ivPrev, ivNext, ivHabitIcon;

    private DatabaseHelper db;
    private Habit habit;

    private int habitId;
    private int selectedDays = 7;

    private Calendar displayedMonth;

    private final int GREEN = Color.rgb(14, 138, 98);
    private final int RED = Color.rgb(255, 90, 54);
    private final int DARK = Color.rgb(31, 41, 55);
    private final int GREY = Color.rgb(145, 155, 165);
    private final int LIGHT_GREEN = Color.rgb(227, 245, 236);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        db = new DatabaseHelper(this);

        initializeViews();

        habitId = getIntent().getIntExtra("habit_id",
                getIntent().getIntExtra("habitId",
                        getIntent().getIntExtra("id", -1)));

        displayedMonth = Calendar.getInstance();

        if (habitId == -1) {
            finish();
            return;
        }

        habit = db.getHabit(habitId);

        if (habit == null) {
            finish();
            return;
        }

        loadHabitDetails();
        setupListeners();
        renderCalendar();
    }

    private void initializeViews() {

        tv7Days = findViewById(R.id.tv7Days);
        tv30Days = findViewById(R.id.tv30Days);
        tvMonth = findViewById(R.id.tvMonth);

        tvName = findViewById(R.id.tvName);
        tvCategory = findViewById(R.id.tvCategory);

        grid = findViewById(R.id.gridCalendar);

        ivBack = findViewById(R.id.ivBack);
        ivPrev = findViewById(R.id.ivPrev);
        ivNext = findViewById(R.id.ivNext);
        ivHabitIcon = findViewById(R.id.ivHabitIcon);
    }

    private void loadHabitDetails() {

        tvName.setText(habit.name);

        tvCategory.setText(
                habit.category == null ? "General" : habit.category
        );

        ivHabitIcon.setImageResource(
                android.R.drawable.ic_menu_today
        );

        ivHabitIcon.setColorFilter(GREEN);
    }

    private void setupListeners() {

        ivBack.setOnClickListener(v -> finish());

        tv7Days.setOnClickListener(v -> {
            selectedDays = 7;
            updateTabs();
            renderCalendar();
        });

        tv30Days.setOnClickListener(v -> {
            selectedDays = 30;
            updateTabs();
            renderCalendar();
        });

        ivPrev.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            renderCalendar();
        });

        ivNext.setOnClickListener(v -> {

            Calendar current = Calendar.getInstance();

            if (displayedMonth.get(Calendar.YEAR) < current.get(Calendar.YEAR)
                    || (displayedMonth.get(Calendar.YEAR) == current.get(Calendar.YEAR)
                    && displayedMonth.get(Calendar.MONTH) < current.get(Calendar.MONTH))) {

                displayedMonth.add(Calendar.MONTH, 1);
                renderCalendar();
            }
        });

        updateTabs();
    }

    private void updateTabs() {

        if (selectedDays == 7) {

            tv7Days.setBackgroundResource(R.drawable.bg_tab_selected);
            tv7Days.setTextColor(Color.WHITE);

            tv30Days.setBackgroundResource(R.drawable.bg_tab_unselected);
            tv30Days.setTextColor(GREY);

        } else {

            tv30Days.setBackgroundResource(R.drawable.bg_tab_selected);
            tv30Days.setTextColor(Color.WHITE);

            tv7Days.setBackgroundResource(R.drawable.bg_tab_unselected);
            tv7Days.setTextColor(GREY);
        }
    }

    private void renderCalendar() {

        grid.removeAllViews();

        SimpleDateFormat monthFormat =
                new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        tvMonth.setText(monthFormat.format(displayedMonth.getTime()));

        Calendar firstDay = (Calendar) displayedMonth.clone();

        firstDay.set(Calendar.DAY_OF_MONTH, 1);

        int totalDays = firstDay.getActualMaximum(Calendar.DAY_OF_MONTH);

        int startDay = firstDay.get(Calendar.DAY_OF_WEEK);

        // Monday = 0, Tuesday = 1 ... Sunday = 6
        int offset = (startDay + 5) % 7;

        Set<String> checkedDates = db.getCheckedDates(habitId);

        Calendar today = Calendar.getInstance();

        Calendar cutoff = (Calendar) today.clone();
        cutoff.add(Calendar.DAY_OF_YEAR, -(selectedDays - 1));

        String createdAt = habit.createdAt;

        for (int i = 0; i < offset; i++) {
            addEmptyCell();
        }

        for (int day = 1; day <= totalDays; day++) {

            Calendar date = (Calendar) firstDay.clone();
            date.set(Calendar.DAY_OF_MONTH, day);

            String dateString = DatabaseHelper.format(date);

            boolean isFuture = date.after(today);

            boolean isBeforeCreation =
                    createdAt != null && dateString.compareTo(createdAt) < 0;

            boolean inSelectedRange =
                    !date.before(cutoff) && !date.after(today);

            boolean isDone = checkedDates.contains(dateString) && inSelectedRange;

            boolean isMissed =
                    !isFuture && !isBeforeCreation
                            && inSelectedRange && !isDone;

            addDayCell(day, isDone, isMissed,
                    isFuture, dateString);
        }
    }

    private void addEmptyCell() {

        TextView empty = new TextView(this);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();

        params.width = 0;
        params.height = dp(42);

        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED, 1f
        );

        params.setMargins(dp(2), dp(3), dp(2), dp(3));

        grid.addView(empty, params);
    }

    private void addDayCell(
            int day,
            boolean isDone,
            boolean isMissed,
            boolean isFuture,
            String dateString) {

        TextView cell = new TextView(this);

        cell.setText(String.valueOf(day));
        cell.setTextSize(13);
        cell.setGravity(Gravity.CENTER);
        cell.setTypeface(null, Typeface.BOLD);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();

        params.width = 0;
        params.height = dp(42);

        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED, 1f
        );

        params.setMargins(dp(2), dp(3), dp(2), dp(3));

        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(10));

        if (isDone) {

            background.setColor(GREEN);
            cell.setTextColor(Color.WHITE);

        } else if (isMissed) {

            background.setColor(RED);
            cell.setTextColor(Color.WHITE);

        } else {

            background.setColor(Color.TRANSPARENT);
            cell.setTextColor(isFuture ? GREY : DARK);
        }

        cell.setBackground(background);

        // Highlight today's date with a border if not completed.
        if (dateString.equals(DatabaseHelper.today()) && !isDone) {

            GradientDrawable todayBackground = new GradientDrawable();

            todayBackground.setColor(
                    isMissed ? RED : LIGHT_GREEN
            );

            todayBackground.setCornerRadius(dp(10));

            todayBackground.setStroke(dp(1), GREEN);

            cell.setBackground(todayBackground);

            cell.setTextColor(isMissed ? Color.WHITE : GREEN);
        }

        grid.addView(cell, params);
    }

    private int dp(int value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && habitId != -1) {
            habit = db.getHabit(habitId);

            if (habit != null && tvName != null) {
                loadHabitDetails();
                renderCalendar();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null) {
            db.close();
        }
    }
}
