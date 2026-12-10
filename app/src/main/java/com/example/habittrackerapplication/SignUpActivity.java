
package com.example.habittrackerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirm;
    private DatabaseHelper db;
    private Session session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        db = new DatabaseHelper(this);
        session = new Session(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);

        ImageView ivToggle = findViewById(R.id.ivTogglePassword);
        ImageView ivToggleConfirm = findViewById(R.id.ivToggleConfirm);

        ivToggle.setOnClickListener(v ->
                UiHelper.togglePassword(etPassword, ivToggle));

        ivToggleConfirm.setOnClickListener(v ->
                UiHelper.togglePassword(etConfirm, ivToggleConfirm));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());

        findViewById(R.id.btnSignUp).setOnClickListener(v -> signUp());
    }

    private void signUp() {

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        if (name.isEmpty()) {
            etName.setError("Enter your full name");
            return;
        }

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirm)) {
            etConfirm.setError("Passwords do not match");
            return;
        }

        if (db.emailExists(email)) {
            etEmail.setError("This email is already registered");
            return;
        }

        long userId = db.registerUser(name, email, password);

        if (userId == -1) {
            Toast.makeText(this, "Account creation failed",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        session.setLoggedIn(userId, name, email);

        Toast.makeText(this, "Account created successfully",
                Toast.LENGTH_SHORT).show();

        Intent i = new Intent(this, HomeActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(i);
        finish();
    }
}
