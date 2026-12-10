
package com.example.habittrackerapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private CheckBox cbRemember;
    private DatabaseHelper db;
    private Session session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        session = new Session(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);

        ImageView ivToggle = findViewById(R.id.ivTogglePassword);

        ivToggle.setOnClickListener(v ->
                UiHelper.togglePassword(etPassword, ivToggle));

        findViewById(R.id.btnLogin).setOnClickListener(v -> login());

        findViewById(R.id.tvSignUp).setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));

        findViewById(R.id.tvForgot).setOnClickListener(v ->
                Toast.makeText(this,
                        "Password reset is not available in this offline version.",
                        Toast.LENGTH_SHORT).show());
    }

    private void login() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            return;
        }

        long userId = db.loginUser(email, password);

        if (userId == -1) {
            Toast.makeText(this, "Incorrect email or password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String name = db.getUserName(userId);

        session.setLoggedIn(userId, name, email);

        Intent i = new Intent(this, HomeActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(i);
        finish();
    }
}
