package model;

/**
 * Represents the priority level of a task.
 * Ordered from lowest to highest importance.
 */
public enum TaskPriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    /**
     * Safely converts a string to a TaskPriority, case-insensitive.
     * @param value the string to convert
     * @return matching TaskPriority
     * @throws IllegalArgumentException if the value does not match any priority
     */
    public static TaskPriority fromString(String value) {
        return TaskPriority.valueOf(value.trim().toUpperCase());
    }
}
