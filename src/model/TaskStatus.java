package model;

/**
 * Represents the current status of a task in its lifecycle.
 */
public enum TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED;

    public static TaskStatus fromString(String value) {
        return TaskStatus.valueOf(value.trim().toUpperCase().replace(" ", "_"));
    }
}
