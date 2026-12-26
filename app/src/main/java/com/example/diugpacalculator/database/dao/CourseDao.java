package com.example.diugpacalculator.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.diugpacalculator.database.entity.Course;

import java.util.List;

@Dao
public interface CourseDao {

    @Insert
    long insert(Course course);

    @Update
    void update(Course course);

    @Delete
    void delete(Course course);

    /** Reset one semester: remove its courses but keep the semester. */
    @Query("DELETE FROM courses WHERE semesterId = :semesterId")
    void deleteBySemester(long semesterId);

    @Query("SELECT * FROM courses WHERE courseId = :id")
    Course findById(long id);

    @Query("SELECT * FROM courses WHERE semesterId = :semesterId ORDER BY courseId")
    LiveData<List<Course>> observeBySemester(long semesterId);

    @Query("SELECT * FROM courses ORDER BY courseId")
    LiveData<List<Course>> observeAll();
}
