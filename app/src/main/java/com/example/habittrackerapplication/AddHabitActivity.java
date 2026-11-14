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

    private EditText etHabitName;
    private Spinner spCategory, spFrequency;
    private ImageView ivCategoryIcon;
    private int habitId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        etHabitName = findViewById(R.id.etHabitName);
        spCategory = findViewById(R.id.spCategory);
        spFrequency = findViewById(R.id.spFrequency);
        ivCategoryIcon = findViewById(R.id.ivCategoryIcon);
    }
}