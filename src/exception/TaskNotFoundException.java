package exception;

/**
 * Thrown when an operation references a task ID that does not exist.
 */
public class TaskNotFoundException extends Exception {
    public TaskNotFoundException(int taskId) {
        super("Task with ID " + taskId + " was not found.");
    }
}
