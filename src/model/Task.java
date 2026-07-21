package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a single task in the To-Do List Manager.
 * Encapsulates all task data: identity, descriptive fields,
 * classification (priority/category), status, and timestamps.
 */
public class Task {

    private final int id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskCategory category;
    private TaskStatus status;
    private LocalDate dueDate;          // nullable - task may have no due date
    private final LocalDateTime createdDate;
    private LocalDateTime completedDate; // nullable - set only when completed

    public Task(int id, String title, String description, TaskPriority priority,
                TaskCategory category, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.dueDate = dueDate;
        this.status = TaskStatus.PENDING;
        this.createdDate = LocalDateTime.now();
        this.completedDate = null;
    }

    // Full constructor used when reconstructing a task from the storage file
    public Task(int id, String title, String description, TaskPriority priority,
                TaskCategory category, TaskStatus status, LocalDate dueDate,
                LocalDateTime createdDate, LocalDateTime completedDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.status = status;
        this.dueDate = dueDate;
        this.createdDate = createdDate;
        this.completedDate = completedDate;
    }

    // ---------- Getters ----------
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskPriority getPriority() { return priority; }
    public TaskCategory getCategory() { return category; }
    public TaskStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public LocalDateTime getCompletedDate() { return completedDate; }

    // ---------- Setters (encapsulation: controlled mutation) ----------
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public void setCategory(TaskCategory category) { this.category = category; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public void setStatus(TaskStatus status) {
        this.status = status;
        if (status == TaskStatus.COMPLETED) {
            this.completedDate = LocalDateTime.now();
        } else {
            this.completedDate = null;
        }
    }

    public boolean isOverdue() {
        if (dueDate == null || status == TaskStatus.COMPLETED) {
            return false;
        }
        return dueDate.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("ID: %-4d | %-25s | Priority: %-8s | Category: %-9s | Status: %-11s",
                id, title, priority, category, status));
        if (dueDate != null) {
            sb.append(" | Due: ").append(dueDate);
            if (isOverdue()) sb.append(" (OVERDUE)");
        } else {
            sb.append(" | Due: -");
        }
        return sb.toString();
    }

    public String toDetailedString() {
        return "-------------------------------------------\n"
                + "Task ID       : " + id + "\n"
                + "Title         : " + title + "\n"
                + "Description   : " + (description == null || description.isBlank() ? "-" : description) + "\n"
                + "Priority      : " + priority + "\n"
                + "Category      : " + category + "\n"
                + "Status        : " + status + "\n"
                + "Due Date      : " + (dueDate == null ? "-" : dueDate) + (isOverdue() ? "  (OVERDUE)" : "") + "\n"
                + "Created On    : " + createdDate + "\n"
                + "Completed On  : " + (completedDate == null ? "-" : completedDate) + "\n"
                + "-------------------------------------------";
    }
}
