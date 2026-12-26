package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.adapters.CourseAdapter;
import com.example.diugpacalculator.database.AppDatabase;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;
import com.example.diugpacalculator.utils.Dialogs;
import com.example.diugpacalculator.utils.GpaCalculator;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class SemesterDetailsActivity extends BaseActivity {

    private final CourseAdapter adapter = new CourseAdapter(null);
    private Semester semester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_semester_details, true);
        AppDatabase db = AppDatabase.get(this);
        long id = getIntent().getLongExtra(GpaCalculatorActivity.EXTRA_SEMESTER_ID, 0);

        RecyclerView list = findViewById(R.id.recyclerCourses);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.buttonManageCourses).setOnClickListener(v -> {
            Intent intent = new Intent(this, GpaCalculatorActivity.class);
            intent.putExtra(GpaCalculatorActivity.EXTRA_SEMESTER_ID, id);
            startActivity(intent);
        });
        findViewById(R.id.buttonRename).setOnClickListener(v -> {
            if (semester != null) {
                Dialogs.semesterName(this, semester.semesterName, name ->
                        AppDatabase.runInBackground(() -> db.semesterDao().rename(id, name)));
            }
        });
        findViewById(R.id.buttonReset).setOnClickListener(v ->
                Dialogs.confirm(this, R.string.reset_semester_title,
                        R.string.reset_semester_message, R.string.reset,
                        () -> AppDatabase.runInBackground(
                                () -> db.courseDao().deleteBySemester(id))));
        findViewById(R.id.buttonDeleteSemester).setOnClickListener(v ->
                Dialogs.confirm(this, R.string.delete_semester_title,
                        R.string.delete_semester_message, R.string.delete,
                        () -> AppDatabase.runInBackground(() -> db.semesterDao().delete(id))));

        db.semesterDao().observeById(id).observe(this, this::showSemester);
        db.courseDao().observeBySemester(id).observe(this, this::showCourses);
    }

    private void showSemester(Semester result) {
        if (result == null) { // Deleted.
            finish();
            return;
        }
        semester = result;
        TextView name = findViewById(R.id.textName);
        TextView date = findViewById(R.id.textDate);
        name.setText(result.semesterName);
        date.setText(getString(R.string.created_on,
                DateFormat.getDateInstance().format(new Date(result.createdDate))));
    }

    private void showCourses(List<Course> courses) {
        adapter.setCourses(courses);
        TextView gpa = findViewById(R.id.textGpa);
        TextView credits = findViewById(R.id.textCredits);
        gpa.setText(GpaCalculator.format(GpaCalculator.calculateGpa(courses)));
        credits.setText(getString(R.string.total_credits_value,
                GpaCalculator.formatCredits(GpaCalculator.totalCredits(courses))));
        findViewById(R.id.textNoCourses)
                .setVisibility(courses.isEmpty() ? View.VISIBLE : View.GONE);
        findViewById(R.id.buttonReset)
                .setVisibility(courses.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
