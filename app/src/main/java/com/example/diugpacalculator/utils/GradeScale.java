package com.example.diugpacalculator.utils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The DIU grading scale shown by the grading reference screen.
 * Course GPAs are entered directly and do not depend on this list.
 */
public final class GradeScale {

    public static final class Grade {
        public final String letter;
        public final String marks;
        public final double point;

        Grade(String letter, String marks, double point) {
            this.letter = letter;
            this.marks = marks;
            this.point = point;
        }
    }

    private static final List<Grade> GRADES = Collections.unmodifiableList(Arrays.asList(
            new Grade("A+", "80–100", 4.00),
            new Grade("A", "75–79", 3.75),
            new Grade("A-", "70–74", 3.50),
            new Grade("B+", "65–69", 3.25),
            new Grade("B", "60–64", 3.00),
            new Grade("B-", "55–59", 2.75),
            new Grade("C+", "50–54", 2.50),
            new Grade("C", "45–49", 2.25),
            new Grade("D", "40–44", 2.00),
            new Grade("F", "0–39", 0.00)
    ));

    private GradeScale() {
    }

    public static List<Grade> all() {
        return GRADES;
    }

    public static String[] letters() {
        String[] letters = new String[GRADES.size()];
        for (int i = 0; i < letters.length; i++) {
            letters[i] = GRADES.get(i).letter;
        }
        return letters;
    }

    public static boolean isValid(String letter) {
        return find(letter) != null;
    }

    /** Converts a letter grade to its grade point. */
    public static double pointFor(String letter) {
        Grade grade = find(letter);
        if (grade == null) {
            throw new IllegalArgumentException("Unknown grade: " + letter);
        }
        return grade.point;
    }

    private static Grade find(String letter) {
        if (letter == null) {
            return null;
        }
        for (Grade grade : GRADES) {
            if (grade.letter.equals(letter)) {
                return grade;
            }
        }
        return null;
    }
}
