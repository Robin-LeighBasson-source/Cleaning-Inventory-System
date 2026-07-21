package exception;

/**
 * Thrown when user-supplied data fails a business validation rule
 * (missing required field, invalid email format, negative quantity, etc).
 * Kept separate from SQLException so the UI can show a clean, friendly
 * message instead of a raw database error.
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
