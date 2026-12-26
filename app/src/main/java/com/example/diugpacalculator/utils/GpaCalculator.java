package com.example.diugpacalculator.utils;

import com.example.diugpacalculator.database.entity.Course;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * GPA = CGPA formula = sum(credit x grade point) / sum(credit).
 * BigDecimal is used so that values such as 3.125 round correctly to 3.13.
 */
public final class GpaCalculator {

    private GpaCalculator() {
    }

    /** GPA of one semester: pass only that semester's courses. */
    public static double calculateGpa(List<Course> semesterCourses) {
        return weightedAverage(semesterCourses);
    }

    /**
     * Overall CGPA: pass the courses of ALL semesters together.
     * Semester GPAs are never averaged.
     */
    public static double calculateCgpa(List<Course> allCourses) {
        return weightedAverage(allCourses);
    }

    /** All credits that count in the GPA, including failed (F) courses. */
    public static double totalCredits(List<Course> courses) {
        BigDecimal total = BigDecimal.ZERO;
        if (courses != null) {
            for (Course course : courses) {
                if (isCountable(course)) {
                    total = total.add(BigDecimal.valueOf(course.creditHours));
                }
            }
        }
        return total.doubleValue();
    }

    /** Credits of passed courses only (grade point above zero). */
    public static double completedCredits(List<Course> courses) {
        BigDecimal total = BigDecimal.ZERO;
        if (courses != null) {
            for (Course course : courses) {
                if (isCountable(course) && course.gradePoint > 0) {
                    total = total.add(BigDecimal.valueOf(course.creditHours));
                }
            }
        }
        return total.doubleValue();
    }

    /** Two decimal places, for example 3.50. */
    public static String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0.00";
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /** Credits without needless zeros, for example 3 or 1.5. */
    public static String formatCredits(double credits) {
        if (!Double.isFinite(credits) || credits == 0) {
            return "0";
        }
        return BigDecimal.valueOf(credits).stripTrailingZeros().toPlainString();
    }

    private static double weightedAverage(List<Course> courses) {
        BigDecimal points = BigDecimal.ZERO;
        BigDecimal credits = BigDecimal.ZERO;
        if (courses != null) {
            for (Course course : courses) {
                if (isCountable(course)) {
                    BigDecimal credit = BigDecimal.valueOf(course.creditHours);
                    BigDecimal point = BigDecimal.valueOf(course.gradePoint);
                    points = points.add(credit.multiply(point));
                    credits = credits.add(credit);
                }
            }
        }
        if (credits.signum() == 0) {
            return 0.0; // No courses: avoid division by zero.
        }
        return points.divide(credits, 10, RoundingMode.HALF_UP).doubleValue();
    }

    private static boolean isCountable(Course course) {
        return course != null
                && course.creditHours > 0
                && !Double.isInfinite(course.creditHours)
                && !Double.isNaN(course.gradePoint)
                && !Double.isInfinite(course.gradePoint)
                && course.gradePoint >= 0
                && course.gradePoint <= 4
                && course.grade != null
                && !course.grade.isEmpty();
    }
}
