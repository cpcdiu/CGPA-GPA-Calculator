package com.example.diugpacalculator.activities;

import android.os.Bundle;
import android.text.Editable;
import android.widget.ArrayAdapter;
import android.widget.Button;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.database.AppDatabase;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.utils.GpaCalculator;
import com.example.diugpacalculator.utils.GradeScale;
import com.example.diugpacalculator.utils.InputValidator;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class AddEditCourseActivity extends BaseActivity {

    public static final String EXTRA_COURSE_ID = "course_id";
    private static final String STATE_LOADED = "loaded";
    private static final String STATE_GRADE = "grade";
    private static final String STATE_GRADE_POINT = "grade_point";

    private TextInputEditText inputName;
    private TextInputEditText inputCredits;
    private MaterialAutoCompleteTextView dropdownGrade;
    private Button buttonSave;

    private long semesterId;
    private long courseId; // 0 means a new course
    private String selectedGrade = "";
    private double selectedGradePoint;
    private final List<String> gradeOptions = new ArrayList<>();
    private boolean loaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_add_edit_course, true);

        semesterId = getIntent().getLongExtra(GpaCalculatorActivity.EXTRA_SEMESTER_ID, 0);
        courseId = getIntent().getLongExtra(EXTRA_COURSE_ID, 0);
        if (semesterId == 0) {
            finish();
            return;
        }
        if (courseId != 0) {
            setTitle(R.string.title_edit_course);
        }

        inputName = findViewById(R.id.inputCourseName);
        inputCredits = findViewById(R.id.inputCredits);
        dropdownGrade = findViewById(R.id.dropdownGrade);
        buttonSave = findViewById(R.id.buttonSaveCourse);

        for (GradeScale.Grade grade : GradeScale.all()) {
            gradeOptions.add(getString(R.string.grade_option_format, grade.letter,
                    GpaCalculator.format(grade.point)));
        }
        dropdownGrade.setAdapter(new ArrayAdapter<>(this, R.layout.item_dropdown,
                gradeOptions));
        dropdownGrade.setOnItemClickListener((parent, view, position, id) ->
                selectGrade(position));
        buttonSave.setOnClickListener(v -> save());

        if (savedInstanceState != null) {
            loaded = savedInstanceState.getBoolean(STATE_LOADED);
            showGrade(savedInstanceState.getString(STATE_GRADE, ""),
                    savedInstanceState.getDouble(STATE_GRADE_POINT));
        }
        if (courseId != 0 && !loaded) {
            loadCourse();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_LOADED, loaded);
        outState.putString(STATE_GRADE, selectedGrade);
        outState.putDouble(STATE_GRADE_POINT, selectedGradePoint);
    }

    private void loadCourse() {
        buttonSave.setEnabled(false);
        AppDatabase db = AppDatabase.get(this);
        AppDatabase.runInBackground(() -> {
            Course course = db.courseDao().findById(courseId);
            runOnUiThread(() -> {
                if (course == null) {
                    finish();
                    return;
                }
                inputName.setText(course.courseName);
                inputCredits.setText(GpaCalculator.formatCredits(course.creditHours));
                showGrade(course.grade, course.gradePoint);
                loaded = true;
                buttonSave.setEnabled(true);
            });
        });
    }

    private void selectGrade(int position) {
        if (position >= GradeScale.all().size()) {
            selectedGrade = Course.NUMERIC_GRADE;
            return;
        }
        GradeScale.Grade grade = GradeScale.all().get(position);
        selectedGrade = grade.letter;
        selectedGradePoint = grade.point;
    }

    private void showGrade(String grade, double gradePoint) {
        selectedGrade = GradeScale.isValid(grade) ? grade : "";
        selectedGradePoint = gradePoint;
        int selectedPosition = -1;
        if (!selectedGrade.isEmpty()) {
            for (int i = 0; i < GradeScale.all().size(); i++) {
                if (GradeScale.all().get(i).letter.equals(selectedGrade)) {
                    selectedPosition = i;
                    break;
                }
            }
        } else {
            for (int i = 0; i < GradeScale.all().size(); i++) {
                GradeScale.Grade option = GradeScale.all().get(i);
                if (Double.compare(option.point, gradePoint) == 0) {
                    selectedPosition = i;
                    selectedGrade = option.letter;
                    selectedGradePoint = option.point;
                    break;
                }
            }
        }

        if (selectedPosition == -1 && gradePoint >= 0 && gradePoint <= 4) {
            String savedGradeOption = getString(R.string.saved_gpa_option,
                    GpaCalculator.format(gradePoint));
            gradeOptions.add(savedGradeOption);
            dropdownGrade.setAdapter(new ArrayAdapter<>(this, R.layout.item_dropdown,
                    gradeOptions));
            selectedPosition = gradeOptions.size() - 1;
            selectedGrade = Course.NUMERIC_GRADE;
        }
        if (selectedPosition >= 0) {
            dropdownGrade.setText(gradeOptions.get(selectedPosition), false);
        } else {
            dropdownGrade.setText("", false);
            selectedGrade = "";
        }
    }

    private void save() {
        String name = textOf(inputName.getText());
        Double credits = InputValidator.parseCredits(textOf(inputCredits.getText()));

        boolean valid = check(R.id.layoutCourseName, !name.isEmpty(), R.string.error_course_name);
        valid &= check(R.id.layoutCredits, credits != null, R.string.error_credits);
        valid &= check(R.id.layoutGrade, !selectedGrade.isEmpty(), R.string.error_grade);
        if (!valid) {
            return;
        }

        Course course = new Course();
        course.courseId = courseId;
        course.semesterId = semesterId;
        course.courseName = name;
        course.creditHours = credits;
        course.grade = selectedGrade;
        course.gradePoint = selectedGradePoint;

        buttonSave.setEnabled(false); // Prevents saving twice on a double tap.
        AppDatabase db = AppDatabase.get(this);
        AppDatabase.runInBackground(() -> {
            if (courseId == 0) {
                db.courseDao().insert(course);
            } else {
                db.courseDao().update(course);
            }
            runOnUiThread(this::finish);
        });
    }

    private boolean check(int layoutId, boolean ok, int errorMessage) {
        TextInputLayout layout = findViewById(layoutId);
        layout.setError(ok ? null : getString(errorMessage));
        return ok;
    }

    private static String textOf(Editable text) {
        return text == null ? "" : text.toString().trim();
    }
}
