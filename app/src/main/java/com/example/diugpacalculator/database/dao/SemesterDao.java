package com.example.diugpacalculator.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.diugpacalculator.database.entity.Semester;

import java.util.List;

@Dao
public interface SemesterDao {

    @Insert
    long insert(Semester semester);

    @Query("UPDATE semesters SET semesterName = :name WHERE semesterId = :id")
    void rename(long id, String name);

    /** Courses of this semester are removed by the CASCADE foreign key. */
    @Query("DELETE FROM semesters WHERE semesterId = :id")
    void delete(long id);

    @Query("DELETE FROM semesters")
    void deleteAll();

    @Query("SELECT * FROM semesters ORDER BY createdDate DESC, semesterId DESC")
    LiveData<List<Semester>> observeAll();

    @Query("SELECT * FROM semesters WHERE semesterId = :id")
    LiveData<Semester> observeById(long id);
}
