package com.example.diugpacalculator.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.adapters.CourseAdapter;
import com.example.diugpacalculator.database.AppDatabase;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;
import com.example.diugpacalculator.utils.Dialogs;
import com.example.diugpacalculator.utils.GpaCalculator;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

public class GpaCalculatorActivity extends BaseActivity implements CourseAdapter.Listener {

    public static final String EXTRA_SEMESTER_ID = "semester_id";
    private static final String STATE_SELECTED = "selected_semester";

    private final CourseAdapter adapter = new CourseAdapter(this);
    private final Observer<List<Course>> coursesObserver = this::showCourses;

    private AppDatabase db;
    private List<Semester> semesters = new ArrayList<>();
    private LiveData<List<Course>> coursesSource;
    private long selectedId;
    private MaterialAutoCompleteTextView dropdown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_gpa_calculator, true);
        db = AppDatabase.get(this);

        dropdown = findViewById(R.id.dropdownSemester);
        RecyclerView list = findViewById(R.id.recyclerCourses);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        dropdown.setOnItemClickListener((parent, view, position, id) ->
                selectSemester(semesters.get(position).semesterId));
        findViewById(R.id.buttonNewSemester).setOnClickListener(v ->
                Dialogs.semesterName(this, null, this::createSemester));
        findViewById(R.id.buttonAddCourse).setOnClickListener(v -> openCourse(0));
        findViewById(R.id.buttonResetSemester).setOnClickListener(v -> {
            long id = selectedId;
            Dialogs.confirm(this, R.string.reset_semester_title, R.string.reset_semester_message,
                    R.string.reset, () -> AppDatabase.runInBackground(
                            () -> db.courseDao().deleteBySemester(id)));
        });

        long initialId = savedInstanceState != null
                ? savedInstanceState.getLong(STATE_SELECTED)
                : getIntent().getLongExtra(EXTRA_SEMESTER_ID, 0);
        if (initialId != 0) {
            selectSemester(initialId);
        }
        showCourses(new ArrayList<>());
        db.semesterDao().observeAll().observe(this, this::showSemesters);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_SELECTED, selectedId);
    }

    private void createSemester(String name) {
        Semester semester = new Semester();
        semester.semesterName = name;
        semester.createdDate = System.currentTimeMillis();
        AppDatabase.runInBackground(() -> {
            long id = db.semesterDao().insert(semester);
            runOnUiThread(() -> selectSemester(id));
        });
    }

    private void showSemesters(List<Semester> list) {
        semesters = list;
        String[] names = new String[list.size()];
        boolean selectedExists = false;
        for (int i = 0; i < names.length; i++) {
            names[i] = list.get(i).semesterName;
            selectedExists |= list.get(i).semesterId == selectedId;
        }
        dropdown.setAdapter(new ArrayAdapter<>(this, R.layout.item_dropdown, names));

        if (!selectedExists) {
            if (list.isEmpty()) {
                clearSelection();
            } else {
                selectSemester(list.get(0).semesterId);
            }
        }
        boolean empty = list.isEmpty();
        findViewById(R.id.textNoSemester).setVisibility(empty ? View.VISIBLE : View.GONE);
        findViewById(R.id.layoutSemesterContent).setVisibility(empty ? View.GONE : View.VISIBLE);
        showSelectedName();
    }

    private void showSelectedName() {
        for (Semester semester : semesters) {
            if (semester.semesterId == selectedId) {
                dropdown.setText(semester.semesterName, false);
                return;
            }
        }
    }

    private void selectSemester(long id) {
        clearSelection();
        selectedId = id;
        coursesSource = db.courseDao().observeBySemester(id);
        coursesSource.observe(this, coursesObserver);
        showSelectedName();
    }

    private void clearSelection() {
        if (coursesSource != null) {
            coursesSource.removeObserver(coursesObserver);
            coursesSource = null;
        }
        selectedId = 0;
        dropdown.setText("", false);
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
        findViewById(R.id.buttonResetSemester)
                .setVisibility(courses.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void openCourse(long courseId) {
        if (selectedId == 0) {
            return;
        }
        Intent intent = new Intent(this, AddEditCourseActivity.class);
        intent.putExtra(EXTRA_SEMESTER_ID, selectedId);
        intent.putExtra(AddEditCourseActivity.EXTRA_COURSE_ID, courseId);
        startActivity(intent);
    }

    @Override
    public void onEdit(Course course) {
        openCourse(course.courseId);
    }

    @Override
    public void onDelete(Course course) {
        Dialogs.confirm(this, R.string.delete_course_title, R.string.delete_course_message,
                R.string.delete, () -> AppDatabase.runInBackground(
                        () -> db.courseDao().delete(course)));
    }
}
