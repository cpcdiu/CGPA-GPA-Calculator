package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.database.AppDatabase;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;
import com.example.diugpacalculator.utils.Dialogs;
import com.example.diugpacalculator.utils.GpaCalculator;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {

    private List<Semester> semesters = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_main, false);

        findViewById(R.id.cardGpa).setOnClickListener(v -> open(GpaCalculatorActivity.class));
        findViewById(R.id.cardCgpa).setOnClickListener(v -> open(CgpaActivity.class));
        findViewById(R.id.buttonAddCourse).setOnClickListener(v -> addCourseToLatestSemester());
        findViewById(R.id.buttonSemesters).setOnClickListener(v -> open(SemesterListActivity.class));

        AppDatabase db = AppDatabase.get(this);
        db.semesterDao().observeAll().observe(this, list -> {
            semesters = list;
            render();
        });
        db.courseDao().observeAll().observe(this, list -> {
            courses = list;
            render();
        });
    }

    private void render() {
        TextView gpa = findViewById(R.id.textDashboardGpa);
        TextView gpaLabel = findViewById(R.id.textDashboardGpaLabel);
        TextView cgpa = findViewById(R.id.textDashboardCgpa);
        TextView cgpaLabel = findViewById(R.id.textDashboardCgpaLabel);

        List<Course> latest = new ArrayList<>();
        if (semesters.isEmpty()) {
            gpaLabel.setText(R.string.no_semester_yet);
        } else {
            Semester semester = semesters.get(0);
            gpaLabel.setText(semester.semesterName);
            for (Course course : courses) {
                if (course.semesterId == semester.semesterId) {
                    latest.add(course);
                }
            }
        }
        gpa.setText(GpaCalculator.format(GpaCalculator.calculateGpa(latest)));
        cgpa.setText(GpaCalculator.format(GpaCalculator.calculateCgpa(courses)));
        cgpaLabel.setText(getString(R.string.completed_credits_value,
                GpaCalculator.formatCredits(GpaCalculator.completedCredits(courses))));
    }

    private void addCourseToLatestSemester() {
        if (semesters.isEmpty()) {
            Dialogs.semesterName(this, null, name -> {
                Semester semester = new Semester();
                semester.semesterName = name;
                semester.createdDate = System.currentTimeMillis();
                AppDatabase db = AppDatabase.get(this);
                AppDatabase.runInBackground(() -> {
                    long semesterId = db.semesterDao().insert(semester);
                    runOnUiThread(() -> openCourse(semesterId));
                });
            });
            return;
        }
        openCourse(semesters.get(0).semesterId);
    }

    private void openCourse(long semesterId) {
        Intent intent = new Intent(this, AddEditCourseActivity.class);
        intent.putExtra(GpaCalculatorActivity.EXTRA_SEMESTER_ID, semesterId);
        startActivity(intent);
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(this, screen));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear_all) {
            Dialogs.confirm(this, R.string.clear_all_title, R.string.clear_all_message,
                    R.string.delete, () -> {
                        AppDatabase db = AppDatabase.get(this);
                        AppDatabase.runInBackground(() -> db.semesterDao().deleteAll());
                    });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
