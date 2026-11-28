package com.example.habittrackerapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddHabitActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {"Health", "Study", "Fitness", "Personal"};
    private static final String[] FREQUENCIES = {"Daily", "Weekly"};

    private DatabaseHelper db;
    private EditText etHabitName;
    private Spinner spCategory, spFrequency;
    private ImageView ivCategoryIcon;
    private int habitId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        db = new DatabaseHelper(this);
        etHabitName = findViewById(R.id.etHabitName);
        spCategory = findViewById(R.id.spCategory);
        spFrequency = findViewById(R.id.spFrequency);
        ivCategoryIcon = findViewById(R.id.ivCategoryIcon);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CATEGORIES);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        ArrayAdapter<String> freqAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, FREQUENCIES);
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFrequency.setAdapter(freqAdapter);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                UiHelper.styleCategoryIcon(ivCategoryIcon, CATEGORIES[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        habitId = getIntent().getIntExtra("habit_id", -1);
        if (habitId != -1) {
            Habit h = db.getHabit(habitId);
            if (h == null) {
                finish();
                return;
            }
            ((TextView) findViewById(R.id.tvTitle)).setText("Edit Habit");
            ((TextView) findViewById(R.id.tvSubtitle)).setText("Update your habit details.");
            etHabitName.setText(h.name);
            spCategory.setSelection(indexOf(CATEGORIES, h.category));
            spFrequency.setSelection(indexOf(FREQUENCIES, h.frequency));
        }

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return 0;
    }

    private void save() {
        String name = etHabitName.getText().toString().trim();
        if (name.isEmpty()) {
            etHabitName.setError("Enter a habit name");
            return;
        }
        String category = CATEGORIES[spCategory.getSelectedItemPosition()];
        String frequency = FREQUENCIES[spFrequency.getSelectedItemPosition()];

        if (habitId == -1) {
            db.addHabit(name, category, frequency);
            Toast.makeText(this, "Habit added", Toast.LENGTH_SHORT).show();
        } else {
            db.updateHabit(habitId, name, category, frequency);
            Toast.makeText(this, "Habit updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}