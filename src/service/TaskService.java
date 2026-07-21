package service;

import exception.TaskNotFoundException;
import model.*;
import repository.FileTaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Core business logic layer for task management.
 * All CRUD, search, filter, sort, and reporting operations live here,
 * keeping Main.java focused purely on console I/O.
 */
public class TaskService {

    private final List<Task> tasks;
    private final FileTaskRepository repository;
    private int nextId;

    public TaskService(FileTaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>(repository.loadTasks());
        this.nextId = calculateNextId();
    }

    private int calculateNextId() {
        int max = 0;
        for (Task t : tasks) {
            if (t.getId() > max) max = t.getId();
        }
        return max + 1;
    }

    // ---------- CREATE ----------
    public Task addTask(String title, String description, TaskPriority priority,
                         TaskCategory category, LocalDate dueDate) {
        Task task = new Task(nextId++, title, description, priority, category, dueDate);
        tasks.add(task);
        persist();
        return task;
    }

    // ---------- READ ----------
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public Task getTaskById(int id) throws TaskNotFoundException {
        return tasks.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    // ---------- UPDATE ----------
    public void updateTask(int id, String title, String description, TaskPriority priority,
                            TaskCategory category, LocalDate dueDate) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setCategory(category);
        task.setDueDate(dueDate);
        persist();
    }

    public void markCompleted(int id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setStatus(TaskStatus.COMPLETED);
        persist();
    }

    public void markPending(int id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setStatus(TaskStatus.PENDING);
        persist();
    }

    public void markInProgress(int id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setStatus(TaskStatus.IN_PROGRESS);
        persist();
    }

    // ---------- DELETE ----------
    public void deleteTask(int id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        tasks.remove(task);
        persist();
    }

    // ---------- SEARCH / FILTER / SORT ----------
    public List<Task> searchByTitle(String keyword) {
        String lower = keyword.toLowerCase();
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getTitle().toLowerCase().contains(lower)) {
                result.add(t);
            }
        }
        return result;
    }

    public List<Task> filterByStatus(TaskStatus status) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getStatus() == status) result.add(t);
        }
        return result;
    }

    public List<Task> filterByPriority(TaskPriority priority) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getPriority() == priority) result.add(t);
        }
        return result;
    }

    public List<Task> filterByCategory(TaskCategory category) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getCategory() == category) result.add(t);
        }
        return result;
    }

    public List<Task> getOverdueTasks() {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.isOverdue()) result.add(t);
        }
        return result;
    }

    public List<Task> sortByDueDate() {
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparing(
                t -> t.getDueDate() == null ? LocalDate.MAX : t.getDueDate()));
        return sorted;
    }

    public List<Task> sortByPriority() {
        // CRITICAL first, then HIGH, MEDIUM, LOW
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparing(Task::getPriority).reversed());
        return sorted;
    }

    // ---------- REPORTING ----------
    public String generateSummary() {
        int total = tasks.size();
        long pending = tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
        long inProgress = tasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long completed = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long overdue = tasks.stream().filter(Task::isOverdue).count();

        return "===== TASK SUMMARY =====\n"
                + "Total tasks     : " + total + "\n"
                + "Pending         : " + pending + "\n"
                + "In Progress     : " + inProgress + "\n"
                + "Completed       : " + completed + "\n"
                + "Overdue         : " + overdue + "\n"
                + "=========================";
    }

    private void persist() {
        repository.saveTasks(tasks);
    }
}
