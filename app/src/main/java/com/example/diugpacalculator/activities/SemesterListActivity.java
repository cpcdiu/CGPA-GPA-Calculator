package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.adapters.SemesterAdapter;
import com.example.diugpacalculator.database.AppDatabase;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;
import com.example.diugpacalculator.utils.Dialogs;

import java.util.ArrayList;
import java.util.List;

public class SemesterListActivity extends BaseActivity {

    private final SemesterAdapter adapter = new SemesterAdapter(this::openDetails);
    private List<Semester> semesters = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_semester_list, true);
        AppDatabase db = AppDatabase.get(this);

        RecyclerView list = findViewById(R.id.recyclerSemesters);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.buttonNewSemester).setOnClickListener(v ->
                Dialogs.semesterName(this, null, name -> {
                    Semester semester = new Semester();
                    semester.semesterName = name;
                    semester.createdDate = System.currentTimeMillis();
                    AppDatabase.runInBackground(() -> db.semesterDao().insert(semester));
                }));

        db.semesterDao().observeAll().observe(this, result -> {
            semesters = result;
            findViewById(R.id.textNoSemester)
                    .setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.setData(semesters, courses);
        });
        db.courseDao().observeAll().observe(this, result -> {
            courses = result;
            adapter.setData(semesters, courses);
        });
    }

    private void openDetails(Semester semester) {
        Intent intent = new Intent(this, SemesterDetailsActivity.class);
        intent.putExtra(GpaCalculatorActivity.EXTRA_SEMESTER_ID, semester.semesterId);
        startActivity(intent);
    }
}
