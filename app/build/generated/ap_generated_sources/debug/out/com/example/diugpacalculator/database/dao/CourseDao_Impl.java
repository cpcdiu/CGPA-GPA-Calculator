package com.example.diugpacalculator.database.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.diugpacalculator.database.entity.Course;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CourseDao_Impl implements CourseDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Course> __insertionAdapterOfCourse;

  private final EntityDeletionOrUpdateAdapter<Course> __deletionAdapterOfCourse;

  private final EntityDeletionOrUpdateAdapter<Course> __updateAdapterOfCourse;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBySemester;

  public CourseDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCourse = new EntityInsertionAdapter<Course>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `courses` (`courseId`,`semesterId`,`courseName`,`courseCode`,`creditHours`,`grade`,`gradePoint`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Course entity) {
        statement.bindLong(1, entity.courseId);
        statement.bindLong(2, entity.semesterId);
        if (entity.courseName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.courseName);
        }
        if (entity.courseCode == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.courseCode);
        }
        statement.bindDouble(5, entity.creditHours);
        if (entity.grade == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.grade);
        }
        statement.bindDouble(7, entity.gradePoint);
      }
    };
    this.__deletionAdapterOfCourse = new EntityDeletionOrUpdateAdapter<Course>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `courses` WHERE `courseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Course entity) {
        statement.bindLong(1, entity.courseId);
      }
    };
    this.__updateAdapterOfCourse = new EntityDeletionOrUpdateAdapter<Course>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `courses` SET `courseId` = ?,`semesterId` = ?,`courseName` = ?,`courseCode` = ?,`creditHours` = ?,`grade` = ?,`gradePoint` = ? WHERE `courseId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Course entity) {
        statement.bindLong(1, entity.courseId);
        statement.bindLong(2, entity.semesterId);
        if (entity.courseName == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.courseName);
        }
        if (entity.courseCode == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.courseCode);
        }
        statement.bindDouble(5, entity.creditHours);
        if (entity.grade == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.grade);
        }
        statement.bindDouble(7, entity.gradePoint);
        statement.bindLong(8, entity.courseId);
      }
    };
    this.__preparedStmtOfDeleteBySemester = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM courses WHERE semesterId = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final Course course) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfCourse.insertAndReturnId(course);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Course course) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfCourse.handle(course);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Course course) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfCourse.handle(course);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteBySemester(final long semesterId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBySemester.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, semesterId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteBySemester.release(_stmt);
    }
  }

  @Override
  public Course findById(final long id) {
    final String _sql = "SELECT * FROM courses WHERE courseId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
      final int _cursorIndexOfSemesterId = CursorUtil.getColumnIndexOrThrow(_cursor, "semesterId");
      final int _cursorIndexOfCourseName = CursorUtil.getColumnIndexOrThrow(_cursor, "courseName");
      final int _cursorIndexOfCourseCode = CursorUtil.getColumnIndexOrThrow(_cursor, "courseCode");
      final int _cursorIndexOfCreditHours = CursorUtil.getColumnIndexOrThrow(_cursor, "creditHours");
      final int _cursorIndexOfGrade = CursorUtil.getColumnIndexOrThrow(_cursor, "grade");
      final int _cursorIndexOfGradePoint = CursorUtil.getColumnIndexOrThrow(_cursor, "gradePoint");
      final Course _result;
      if (_cursor.moveToFirst()) {
        _result = new Course();
        _result.courseId = _cursor.getLong(_cursorIndexOfCourseId);
        _result.semesterId = _cursor.getLong(_cursorIndexOfSemesterId);
        if (_cursor.isNull(_cursorIndexOfCourseName)) {
          _result.courseName = null;
        } else {
          _result.courseName = _cursor.getString(_cursorIndexOfCourseName);
        }
        if (_cursor.isNull(_cursorIndexOfCourseCode)) {
          _result.courseCode = null;
        } else {
          _result.courseCode = _cursor.getString(_cursorIndexOfCourseCode);
        }
        _result.creditHours = _cursor.getDouble(_cursorIndexOfCreditHours);
        if (_cursor.isNull(_cursorIndexOfGrade)) {
          _result.grade = null;
        } else {
          _result.grade = _cursor.getString(_cursorIndexOfGrade);
        }
        _result.gradePoint = _cursor.getDouble(_cursorIndexOfGradePoint);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<Course>> observeBySemester(final long semesterId) {
    final String _sql = "SELECT * FROM courses WHERE semesterId = ? ORDER BY courseId";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, semesterId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"courses"}, false, new Callable<List<Course>>() {
      @Override
      @Nullable
      public List<Course> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfSemesterId = CursorUtil.getColumnIndexOrThrow(_cursor, "semesterId");
          final int _cursorIndexOfCourseName = CursorUtil.getColumnIndexOrThrow(_cursor, "courseName");
          final int _cursorIndexOfCourseCode = CursorUtil.getColumnIndexOrThrow(_cursor, "courseCode");
          final int _cursorIndexOfCreditHours = CursorUtil.getColumnIndexOrThrow(_cursor, "creditHours");
          final int _cursorIndexOfGrade = CursorUtil.getColumnIndexOrThrow(_cursor, "grade");
          final int _cursorIndexOfGradePoint = CursorUtil.getColumnIndexOrThrow(_cursor, "gradePoint");
          final List<Course> _result = new ArrayList<Course>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Course _item;
            _item = new Course();
            _item.courseId = _cursor.getLong(_cursorIndexOfCourseId);
            _item.semesterId = _cursor.getLong(_cursorIndexOfSemesterId);
            if (_cursor.isNull(_cursorIndexOfCourseName)) {
              _item.courseName = null;
            } else {
              _item.courseName = _cursor.getString(_cursorIndexOfCourseName);
            }
            if (_cursor.isNull(_cursorIndexOfCourseCode)) {
              _item.courseCode = null;
            } else {
              _item.courseCode = _cursor.getString(_cursorIndexOfCourseCode);
            }
            _item.creditHours = _cursor.getDouble(_cursorIndexOfCreditHours);
            if (_cursor.isNull(_cursorIndexOfGrade)) {
              _item.grade = null;
            } else {
              _item.grade = _cursor.getString(_cursorIndexOfGrade);
            }
            _item.gradePoint = _cursor.getDouble(_cursorIndexOfGradePoint);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public LiveData<List<Course>> observeAll() {
    final String _sql = "SELECT * FROM courses ORDER BY courseId";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"courses"}, false, new Callable<List<Course>>() {
      @Override
      @Nullable
      public List<Course> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfSemesterId = CursorUtil.getColumnIndexOrThrow(_cursor, "semesterId");
          final int _cursorIndexOfCourseName = CursorUtil.getColumnIndexOrThrow(_cursor, "courseName");
          final int _cursorIndexOfCourseCode = CursorUtil.getColumnIndexOrThrow(_cursor, "courseCode");
          final int _cursorIndexOfCreditHours = CursorUtil.getColumnIndexOrThrow(_cursor, "creditHours");
          final int _cursorIndexOfGrade = CursorUtil.getColumnIndexOrThrow(_cursor, "grade");
          final int _cursorIndexOfGradePoint = CursorUtil.getColumnIndexOrThrow(_cursor, "gradePoint");
          final List<Course> _result = new ArrayList<Course>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Course _item;
            _item = new Course();
            _item.courseId = _cursor.getLong(_cursorIndexOfCourseId);
            _item.semesterId = _cursor.getLong(_cursorIndexOfSemesterId);
            if (_cursor.isNull(_cursorIndexOfCourseName)) {
              _item.courseName = null;
            } else {
              _item.courseName = _cursor.getString(_cursorIndexOfCourseName);
            }
            if (_cursor.isNull(_cursorIndexOfCourseCode)) {
              _item.courseCode = null;
            } else {
              _item.courseCode = _cursor.getString(_cursorIndexOfCourseCode);
            }
            _item.creditHours = _cursor.getDouble(_cursorIndexOfCreditHours);
            if (_cursor.isNull(_cursorIndexOfGrade)) {
              _item.grade = null;
            } else {
              _item.grade = _cursor.getString(_cursorIndexOfGrade);
            }
            _item.gradePoint = _cursor.getDouble(_cursorIndexOfGradePoint);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
