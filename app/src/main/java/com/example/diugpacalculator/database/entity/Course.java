package com.example.diugpacalculator.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "courses",
        foreignKeys = @ForeignKey(
                entity = Semester.class,
                parentColumns = "semesterId",
                childColumns = "semesterId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("semesterId"))
public class Course {

    public static final String NUMERIC_GRADE = "NUMERIC";

    @PrimaryKey(autoGenerate = true)
    public long courseId;

    public long semesterId;

    @NonNull
    public String courseName = "";

    @NonNull
    public String courseCode = "";

    public double creditHours;

    // Kept for the existing Room schema; legacy letter grades and NUMERIC mark saved GPAs.
    @NonNull
    public String grade = "";

    public double gradePoint;
}
