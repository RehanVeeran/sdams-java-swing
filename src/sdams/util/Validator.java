package sdams.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class Validator {

    public static final int MIN_PASSWORD_LENGTH = 6;

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^0\\d{9,10}$");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private Validator() { }

    public static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return fieldName + " cannot be empty.";
        }
        return null;
    }

    public static String email(String value) {
        if (value == null || !EMAIL.matcher(value.trim()).matches()) {
            return "Enter a valid email address (e.g. name@mail.com).";
        }
        return null;
    }

    /** Malaysian number: digits only, starts with 0, 10 or 11 digits in total. */
    public static String phone(String value) {
        if (value == null || !PHONE.matcher(value.trim()).matches()) {
            return "Phone must be 10-11 digits, starting with 0 (digits only).";
        }
        return null;
    }

    public static String positiveNumber(String value, String fieldName) {
        try {
            if (Double.parseDouble(value.trim()) <= 0) {
                return fieldName + " must be greater than 0.";
            }
            return null;
        } catch (NumberFormatException | NullPointerException e) {
            return fieldName + " must be a number.";
        }
    }

    public static String date(String value) {
        try {
            LocalDate.parse(value.trim());               // yyyy-MM-dd
            return null;
        } catch (DateTimeParseException | NullPointerException e) {
            return "Date must be a real date in the format yyyy-MM-dd.";
        }
    }

    public static String time(String value) {
        try {
            LocalTime.parse(value.trim(), TIME_FORMAT);  // HH:mm
            return null;
        } catch (DateTimeParseException | NullPointerException e) {
            return "Time must be in the format HH:mm (e.g. 09:30).";
        }
    }

    public static String intInRange(String value, int min, int max, String fieldName) {
        try {
            int n = Integer.parseInt(value.trim());
            if (n < min || n > max) {
                return fieldName + " must be between " + min + " and " + max + ".";
            }
            return null;
        } catch (NumberFormatException | NullPointerException e) {
            return fieldName + " must be a whole number.";
        }
    }

    public static String password(String value) {
        if (value == null || value.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.";
        }
        return null;
    }
}
