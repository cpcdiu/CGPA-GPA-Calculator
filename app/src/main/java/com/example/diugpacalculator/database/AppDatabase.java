package com.example.diugpacalculator.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.diugpacalculator.database.dao.CourseDao;
import com.example.diugpacalculator.database.dao.SemesterDao;
import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.database.entity.Semester;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Semester.class, Course.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    public abstract SemesterDao semesterDao();

    public abstract CourseDao courseDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "diu_gpa.db").build();
                }
            }
        }
        return instance;
    }

    /** Room does not allow database writes on the main thread. */
    public static void runInBackground(Runnable task) {
        EXECUTOR.execute(task);
    }
}
