package model;

/**
 * Represents the category a task belongs to.
 */
public enum TaskCategory {
    PERSONAL,
    STUDY,
    WORK,
    HEALTH,
    SHOPPING,
    OTHER;

    public static TaskCategory fromString(String value) {
        return TaskCategory.valueOf(value.trim().toUpperCase());
    }
}
