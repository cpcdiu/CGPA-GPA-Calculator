package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.diugpacalculator.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Shared toolbar and system-bar handling. */
public abstract class BaseActivity extends AppCompatActivity {

    protected void setScreen(int layoutId, boolean showBack) {
        setContentView(layoutId);
        applyInsets();
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(showBack);
        }
        BottomNavigationView navigation = findViewById(R.id.bottomNavigation);
        if (navigation != null) {
            navigation.setOnItemSelectedListener(item -> {
                if (item.getItemId() != selectedNavigationItem()) {
                    Class<?> destination = item.getItemId() == R.id.navigation_home
                            ? MainActivity.class
                            : item.getItemId() == R.id.navigation_semesters
                            ? SemesterListActivity.class : MoreActivity.class;
                    Intent intent = new Intent(this, destination);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                }
                return true;
            });
            navigation.setSelectedItemId(selectedNavigationItem());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView navigation = findViewById(R.id.bottomNavigation);
        if (navigation != null) {
            navigation.setSelectedItemId(selectedNavigationItem());
        }
    }

    private int selectedNavigationItem() {
        if (this instanceof SemesterListActivity) {
            return R.id.navigation_semesters;
        }
        if (this instanceof MoreActivity) {
            return R.id.navigation_more;
        }
        return R.id.navigation_home;
    }

    /** Keeps content clear of the status bar, navigation bar and keyboard. */
    protected void applyInsets() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        View content = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(true);
        controller.setAppearanceLightNavigationBars(true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
