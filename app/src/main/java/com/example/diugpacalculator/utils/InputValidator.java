package com.example.diugpacalculator.utils;

public final class InputValidator {

    public static final double MAX_CREDITS = 20;
    public static final double MAX_GPA = 4;

    private InputValidator() {
    }

    /**
     * Returns the credit hours, or null if the text is not a plain number
     * greater than 0 and at most MAX_CREDITS.
     */
    public static Double parseCredits(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        if (!value.matches("[0-9]+(?:\\.[0-9]{1,2})?|\\.[0-9]{1,2}")) {
            return null;
        }
        double credits = Double.parseDouble(value);
        return credits > 0 && credits <= MAX_CREDITS ? credits : null;
    }

    /** Returns the grade point, or null unless it is between 0 and 4 inclusive. */
    public static Double parseGpa(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        if (!value.matches("[0-9]+(?:\\.[0-9]{1,2})?|\\.[0-9]{1,2}")) {
            return null;
        }
        double gpa = Double.parseDouble(value);
        return gpa >= 0 && gpa <= MAX_GPA ? gpa : null;
    }
}
