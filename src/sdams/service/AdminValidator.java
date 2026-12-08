package sdams.service;

import java.util.regex.Pattern;

/** Validation rules for the administrator form. Returns an error message, or null if valid. */
public final class AdminValidator {

    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,49}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^01\\d{8,9}$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)\\S{8,30}$");

    private AdminValidator() { }

    /**
     * @param isNew true for Add (password required), false for Update (blank password keeps the old one)
     */
    public static String validate(boolean isNew, String name, String email, String phone,
                                  String password) {
        if (!NAME.matcher(name).matches()) {
            return "Full name must be 2-50 letters (spaces, . ' and - are allowed).";
        }
        if (!EMAIL.matcher(email).matches()) {
            return "Email format is invalid, e.g. name@sda.com.";
        }
        if (!PHONE.matcher(phone).matches()) {
            return "Phone must be a Malaysian mobile number with 10-11 digits, e.g. 0123456789.";
        }
        if (password.isEmpty()) {
            return isNew ? "Password is required." : null;
        }
        if (!PASSWORD.matcher(password).matches()) {
            return "Password must be 8-30 characters with at least one letter and one digit.";
        }
        return null;
    }
}
