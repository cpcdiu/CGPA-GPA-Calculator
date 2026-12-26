package com.example.diugpacalculator.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.diugpacalculator.R;
import com.example.diugpacalculator.utils.GpaCalculator;
import com.example.diugpacalculator.utils.GradeScale;

public class GradingSystemActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_grading_system, true);

        LinearLayout table = findViewById(R.id.layoutGradeRows);
        for (GradeScale.Grade grade : GradeScale.all()) {
            View row = getLayoutInflater().inflate(R.layout.item_grade_row, table, false);
            ((TextView) row.findViewById(R.id.textMarks)).setText(grade.marks);
            ((TextView) row.findViewById(R.id.textLetter)).setText(grade.letter);
            ((TextView) row.findViewById(R.id.textPoint))
                    .setText(GpaCalculator.format(grade.point));
            table.addView(row);
        }
    }
}
