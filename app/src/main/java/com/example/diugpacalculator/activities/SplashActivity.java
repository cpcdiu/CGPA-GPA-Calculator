package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.example.diugpacalculator.R;

public class SplashActivity extends BaseActivity {

    private static final long DELAY_MS = 1200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openDashboard = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        applyInsets();
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.postDelayed(openDashboard, DELAY_MS);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(openDashboard);
        super.onStop();
    }
}
