package exception;

/** Thrown when a unique constraint would be violated (username, email, employee ID). */
public class DuplicateEntryException extends Exception {
    public DuplicateEntryException(String message) {
        super(message);
    }
}
