package com.example.diugpacalculator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.diugpacalculator.database.entity.Course;
import com.example.diugpacalculator.utils.GpaCalculator;
import com.example.diugpacalculator.utils.GradeScale;
import com.example.diugpacalculator.utils.InputValidator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GpaCalculatorTest {

    private static Course course(double credits, double gpa) {
        Course course = new Course();
        course.creditHours = credits;
        course.grade = Course.NUMERIC_GRADE;
        course.gradePoint = gpa;
        return course;
    }

    @Test
    public void gradePointsMatchScale() {
        String[] letters = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "D", "F"};
        double[] points = {4.00, 3.75, 3.50, 3.25, 3.00, 2.75, 2.50, 2.25, 2.00, 0.00};
        for (int i = 0; i < letters.length; i++) {
            assertEquals(points[i], GradeScale.pointFor(letters[i]), 0.0);
        }
    }

    @Test
    public void semesterGpaIsCreditWeighted() {
        List<Course> courses = Arrays.asList(course(3, 4.0), course(3, 3.0), course(1, 3.75));
        // (12 + 9 + 3.75) / 7 = 3.5357...
        assertEquals("3.54", GpaCalculator.format(GpaCalculator.calculateGpa(courses)));
        assertEquals(7, GpaCalculator.totalCredits(courses), 0.0);
    }

    @Test
    public void cgpaIsNotTheAverageOfSemesterGpas() {
        List<Course> first = Collections.singletonList(course(1, 4.0));  // GPA 4.00
        List<Course> second = Collections.singletonList(course(3, 3.0));  // GPA 3.00
        List<Course> all = new ArrayList<>(first);
        all.addAll(second);
        // (4 + 9) / 4 = 3.25, while the average of the two GPAs would be 3.50.
        assertEquals("3.25", GpaCalculator.format(GpaCalculator.calculateCgpa(all)));
    }

    @Test
    public void halfValuesRoundUp() {
        List<Course> courses = Arrays.asList(course(3, 3.25), course(3, 3.0));
        assertEquals("3.13", GpaCalculator.format(GpaCalculator.calculateGpa(courses)));
    }

    @Test
    public void failedCourseCountsInGpaButIsNotCompleted() {
        List<Course> courses = Arrays.asList(course(3, 4.0), course(3, 0.0));
        assertEquals("2.00", GpaCalculator.format(GpaCalculator.calculateGpa(courses)));
        assertEquals(6, GpaCalculator.totalCredits(courses), 0.0);
        assertEquals(3, GpaCalculator.completedCredits(courses), 0.0);
    }

    @Test
    public void emptyAndInvalidInputGiveZero() {
        assertEquals("0.00", GpaCalculator.format(
                GpaCalculator.calculateGpa(Collections.<Course>emptyList())));
        assertEquals("0.00", GpaCalculator.format(GpaCalculator.calculateCgpa(null)));
        List<Course> invalid = Arrays.asList(course(0, 4.0), course(-3, 4.0),
                course(3, 4.0), course(Double.NaN, 4.0),
                course(3, Double.NaN), course(3, 4.1));
        invalid.get(2).grade = "";
        assertEquals("0.00", GpaCalculator.format(GpaCalculator.calculateGpa(invalid)));
        assertEquals("0", GpaCalculator.formatCredits(GpaCalculator.totalCredits(invalid)));
    }

    @Test
    public void creditValidation() {
        assertEquals(1.5, InputValidator.parseCredits("1.5"), 0.0);
        assertEquals(3.0, InputValidator.parseCredits(" 3 "), 0.0);
        String[] bad = {"", ".", "3.", "0", "-1", "abc", "NaN", "Infinity",
                "1e2", "20.001", "21", null};
        for (String text : bad) {
            assertNull(InputValidator.parseCredits(text));
        }
    }

    @Test
    public void gpaValidation() {
        assertEquals(0.0, InputValidator.parseGpa("0"), 0.0);
        assertEquals(3.75, InputValidator.parseGpa(" 3.75 "), 0.0);
        assertEquals(4.0, InputValidator.parseGpa("4"), 0.0);
        String[] bad = {"", ".", "4.", "-1", "abc", "NaN", "Infinity",
                "1e2", "4.01", "5", null};
        for (String text : bad) {
            assertNull(InputValidator.parseGpa(text));
        }
    }

    @Test
    public void nullAndUnknownGradesAreInvalid() {
        assertEquals(false, GradeScale.isValid(null));
        assertEquals(false, GradeScale.isValid("Unknown"));
    }
}
