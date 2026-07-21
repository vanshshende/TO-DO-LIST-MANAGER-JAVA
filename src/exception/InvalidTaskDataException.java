package exception;

/**
 * Thrown when task input data (title, date, enum selection, etc.) fails validation.
 */
public class InvalidTaskDataException extends Exception {
    public InvalidTaskDataException(String message) {
        super(message);
    }
}
