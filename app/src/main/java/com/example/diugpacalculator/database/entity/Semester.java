package com.example.diugpacalculator.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "semesters")
public class Semester {

    @PrimaryKey(autoGenerate = true)
    public long semesterId;

    @NonNull
    public String semesterName = "";

    /** Creation time in milliseconds. */
    public long createdDate;
}
