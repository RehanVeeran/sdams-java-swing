package sdams.exception;

import java.util.List;

/**
 * Thrown when user input breaks a business rule (empty field, bad email,
 * duplicate email, record that cannot be deleted...). The message is written
 * for the end user and can be shown directly in a dialog.
 */
public class ValidationException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }

    /** Combines several problems into one message, one per line. */
    public ValidationException(List<String> problems) {
        super(String.join("\n", problems));
    }
}
