package com.example.habittrackerapplication;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1600;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated = false;

    private final Runnable goNext = () -> {
        if (navigated) return;
        navigated = true;
        Session session = new Session(SplashActivity.this);
        Class<?> target = session.isLoggedIn() ? HomeActivity.class : LoginActivity.class;
        startActivity(new Intent(SplashActivity.this, target));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ProgressBar bar = findViewById(R.id.progressSplash);
        ObjectAnimator animator = ObjectAnimator.ofInt(bar, "progress", 0, 100);
        animator.setDuration(1500);
        animator.start();

        handler.postDelayed(goNext, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(goNext);
    }
}