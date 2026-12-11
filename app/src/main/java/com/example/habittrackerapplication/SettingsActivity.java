package com.example.habittrackerapplication;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Session session;

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize Session
        session = new Session(this);

        // Initialize Views
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        ivBack = findViewById(R.id.ivBack);

        // Display Logged-in User Information
        tvProfileName.setText(session.getName());
        tvProfileEmail.setText(session.getEmail());

        // Back Button
        ivBack.setOnClickListener(v -> finish());

        // Logout Button
        findViewById(R.id.btnLogout).setOnClickListener(v ->
                UiHelper.showLogoutDialog(this)
        );
    }
}
