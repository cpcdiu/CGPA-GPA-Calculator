package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.adapters.SemesterAdapter;
import com.example.diugpacalculator.database.AppDatabase;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;
import com.example.diugpacalculator.utils.GpaCalculator;

import java.util.ArrayList;
import java.util.List;

public class CgpaActivity extends BaseActivity {

    private final SemesterAdapter adapter = new SemesterAdapter(this::openDetails);
    private List<Semester> semesters = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_cgpa, true);
        AppDatabase db = AppDatabase.get(this);

        RecyclerView list = findViewById(R.id.recyclerSemesters);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        db.semesterDao().observeAll().observe(this, result -> {
            semesters = result;
            render();
        });
        db.courseDao().observeAll().observe(this, result -> {
            courses = result;
            render();
        });
    }

    private void render() {
        TextView cgpa = findViewById(R.id.textCgpa);
        TextView completed = findViewById(R.id.textCompletedCredits);
        TextView attempted = findViewById(R.id.textAttemptedCredits);
        cgpa.setText(GpaCalculator.format(GpaCalculator.calculateCgpa(courses)));
        completed.setText(getString(R.string.completed_credits_value,
                GpaCalculator.formatCredits(GpaCalculator.completedCredits(courses))));
        attempted.setText(getString(R.string.attempted_credits_value,
                GpaCalculator.formatCredits(GpaCalculator.totalCredits(courses))));
        findViewById(R.id.textNoSemester)
                .setVisibility(semesters.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.setData(semesters, courses);
    }

    private void openDetails(Semester semester) {
        Intent intent = new Intent(this, SemesterDetailsActivity.class);
        intent.putExtra(GpaCalculatorActivity.EXTRA_SEMESTER_ID, semester.semesterId);
        startActivity(intent);
    }
}
