package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;

import com.example.diugpacalculator.R;

public class MoreActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_more, false);

        findViewById(R.id.buttonMoreGpa).setOnClickListener(v ->
                open(GpaCalculatorActivity.class));
        findViewById(R.id.buttonMoreCgpa).setOnClickListener(v ->
                open(CgpaActivity.class));
        findViewById(R.id.buttonMoreGrading).setOnClickListener(v ->
                open(GradingSystemActivity.class));
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(this, screen));
    }
}
