package com.example.habittrackerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private static final String[][] QUOTES = {
            {"Small steps every day lead to big results.", "Unknown"},
            {"The future depends on what you do today.", "Mahatma Gandhi"},
            {"We are what we repeatedly do.", "Will Durant"},
            {"Don't watch the clock; do what it does. Keep going.", "Sam Levenson"}
    };

    private DatabaseHelper db;
    private LinearLayout habitContainer;
    private TextView tvEmpty, tvProgressText, tvGreeting,
            tvDate, tvQuote, tvQuoteAuthor;

    private ProgressBar progressToday;
    private int totalHabits = 0;

    private boolean quoteRequestInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DatabaseHelper(this);

        habitContainer = findViewById(R.id.habitContainer);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvDate = findViewById(R.id.tvDate);
        tvQuote = findViewById(R.id.tvQuote);
        tvQuoteAuthor = findViewById(R.id.tvQuoteAuthor);
        progressToday = findViewById(R.id.progressToday);

        UiHelper.setupBottomNav(this, 0);

        findViewById(R.id.ivProfile).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        findViewById(R.id.btnAddHabit).setOnClickListener(v ->
                startActivity(new Intent(this, AddHabitActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        showHeader();
        loadHabits();
    }

    private void showHeader() {

        Calendar now = Calendar.getInstance();

        int hour = now.get(Calendar.HOUR_OF_DAY);

        String greet = hour < 12 ? "Good Morning" :
                (hour < 17 ? "Good Afternoon" : "Good Evening");

        String fullName = new Session(this).getName().trim();

        String firstName = fullName.isEmpty() ?
                "" : fullName.split("\\s+")[0];

        tvGreeting.setText(greet + ", " + firstName + "!");

        tvDate.setText(
                new SimpleDateFormat(
                        "EEEE, d MMMM",
                        Locale.getDefault()
                ).format(now.getTime())
        );

        fetchDailyQuote();
    }

    private void fetchDailyQuote() {

        QuotePreferences preferences = new QuotePreferences(this);

        // Check if today's quote is already saved
        if (preferences.hasQuoteForToday()) {

            tvQuote.setText(preferences.getQuote());

            tvQuoteAuthor.setText(
                    "— " + preferences.getAuthor()
            );

            return;
        }

        // Prevent duplicate API requests
        if (quoteRequestInProgress) {
            return;
        }

        quoteRequestInProgress = true;

        RetrofitClient.getApi().getRandomQuote().enqueue(
                new Callback<Quote>() {

                    @Override
                    public void onResponse(
                            Call<Quote> call,
                            Response<Quote> response
                    ) {

                        quoteRequestInProgress = false;

                        if (response.isSuccessful()
                                && response.body() != null) {

                            Quote quote = response.body();

                            String quoteText = quote.getQuote();
                            String author = quote.getAuthor();

                            if (quoteText != null
                                    && !quoteText.trim().isEmpty()
                                    && author != null
                                    && !author.trim().isEmpty()) {

                                // Save today's API quote
                                preferences.saveQuote(
                                        quoteText,
                                        author
                                );

                                tvQuote.setText(quoteText);

                                tvQuoteAuthor.setText(
                                        "— " + author
                                );

                            } else {
                                showOfflineQuote();
                            }

                        } else {
                            showOfflineQuote();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Quote> call,
                            Throwable t
                    ) {

                        quoteRequestInProgress = false;

                        Log.e(
                                "QUOTE_API",
                                "Quote API failed",
                                t
                        );

                        showOfflineQuote();
                    }
                }
        );
    }

    private void showOfflineQuote() {

        QuotePreferences preferences = new QuotePreferences(this);

        Calendar now = Calendar.getInstance();

        String[] q = QUOTES[
                now.get(Calendar.DAY_OF_YEAR) % QUOTES.length
                ];

        // Display offline quote
        tvQuote.setText(q[0]);

        tvQuoteAuthor.setText(
                "— " + q[1]
        );

        // Save fallback quote for today
        preferences.saveQuote(q[0], q[1]);
    }

    private void loadHabits() {

        habitContainer.removeAllViews();

        List<Habit> habits = db.getAllHabits();

        totalHabits = habits.size();

        String today = DatabaseHelper.today();

        LayoutInflater inflater = LayoutInflater.from(this);

        for (Habit h : habits) {

            View row = inflater.inflate(
                    R.layout.item_habit,
                    habitContainer,
                    false
            );

            ImageView icon = row.findViewById(R.id.ivIcon);

            TextView name = row.findViewById(R.id.tvName);

            TextView category = row.findViewById(R.id.tvCategory);

            CheckBox cb = row.findViewById(R.id.cbDone);

            UiHelper.styleCategoryIcon(icon, h.category);

            name.setText(h.name);

            category.setText(h.category);

            cb.setChecked(db.isChecked(h.id, today));

            cb.setOnCheckedChangeListener((button, isChecked) -> {

                db.setChecked(h.id, today, isChecked);

                updateProgress();
            });

            row.setOnClickListener(v -> {

                Intent i = new Intent(
                        HomeActivity.this,
                        HabitDetailActivity.class
                );

                i.putExtra("habit_id", h.id);

                startActivity(i);
            });

            habitContainer.addView(row);
        }

        tvEmpty.setVisibility(
                habits.isEmpty() ? View.VISIBLE : View.GONE
        );

        updateProgress();
    }

    private void updateProgress() {

        int done = db.getCheckedCountOn(
                DatabaseHelper.today()
        );

        tvProgressText.setText(
                done + " of " + totalHabits + " done"
        );

        progressToday.setMax(
                Math.max(totalHabits, 1)
        );

        progressToday.setProgress(done);
    }
}
