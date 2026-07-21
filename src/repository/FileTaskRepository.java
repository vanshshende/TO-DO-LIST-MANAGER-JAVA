package repository;

import model.Task;
import model.TaskCategory;
import model.TaskPriority;
import model.TaskStatus;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles local storage of tasks using plain file handling (no external libraries).
 *
 * STORAGE APPROACH CHOSEN: Delimited text file (pipe-separated), one task per line.
 *
 * WHY THIS APPROACH WAS CHOSEN OVER JSON / SERIALIZATION:
 * - Zero external dependencies (no Gson/Jackson needed) so the project compiles
 *   and runs with plain `javac`/`java`, which is ideal for a student / interview project.
 * - Unlike Java object serialization (.ser/.dat), the file stays human-readable,
 *   which makes debugging and demonstrating "local storage" straightforward in screenshots.
 * - Easy to detect and gracefully handle corrupted lines (skip and log) instead of
 *   the whole file becoming unreadable, which is a common risk with binary serialization.
 *
 * File format per line:
 * id|title|description|priority|category|status|dueDate|createdDate|completedDate
 * (dueDate / completedDate may be empty strings when not set)
 */
public class FileTaskRepository {

    private final Path dataFilePath;
    private static final String DELIMITER = "\\|";
    private static final String DELIMITER_WRITE = "|";

    public FileTaskRepository(String filePath) {
        this.dataFilePath = Paths.get(filePath);
        ensureFileExists();
    }

    /** Creates the data file (and parent folder) automatically if it does not exist. */
    private void ensureFileExists() {
        try {
            Path parent = dataFilePath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(dataFilePath)) {
                Files.createFile(dataFilePath);
            }
        } catch (IOException e) {
            System.out.println("Warning: could not initialize data file - " + e.getMessage());
        }
    }

    /**
     * Loads all tasks from the local storage file.
     * Corrupted lines are skipped (with a warning) instead of crashing the app.
     */
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();

        if (!Files.exists(dataFilePath)) {
            // Missing file scenario - treat as a fresh start
            return tasks;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(dataFilePath.toFile()), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;
                try {
                    Task task = parseLine(line);
                    tasks.add(task);
                } catch (Exception ex) {
                    // Corrupted line scenario - skip it, keep the rest of the file usable
                    System.out.println("Warning: skipping corrupted record at line " + lineNumber);
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read data file - " + e.getMessage());
        }

        return tasks;
    }

    /** Persists the full task list to the local storage file, overwriting previous contents. */
    public void saveTasks(List<Task> tasks) {
        ensureFileExists();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dataFilePath.toFile()), StandardCharsets.UTF_8))) {

            for (Task task : tasks) {
                writer.write(toLine(task));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error: could not save tasks to file - " + e.getMessage());
        }
    }

    private String toLine(Task t) {
        return t.getId() + DELIMITER_WRITE
                + escape(t.getTitle()) + DELIMITER_WRITE
                + escape(t.getDescription()) + DELIMITER_WRITE
                + t.getPriority() + DELIMITER_WRITE
                + t.getCategory() + DELIMITER_WRITE
                + t.getStatus() + DELIMITER_WRITE
                + (t.getDueDate() == null ? "" : t.getDueDate()) + DELIMITER_WRITE
                + t.getCreatedDate() + DELIMITER_WRITE
                + (t.getCompletedDate() == null ? "" : t.getCompletedDate());
    }

    private Task parseLine(String line) {
        // -1 limit keeps trailing empty fields (e.g. empty completedDate)
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 9) {
            throw new IllegalArgumentException("Malformed line: expected 9 fields, found " + parts.length);
        }

        int id = Integer.parseInt(parts[0].trim());
        String title = unescape(parts[1]);
        String description = unescape(parts[2]);
        TaskPriority priority = TaskPriority.valueOf(parts[3].trim());
        TaskCategory category = TaskCategory.valueOf(parts[4].trim());
        TaskStatus status = TaskStatus.valueOf(parts[5].trim());
        LocalDate dueDate = parts[6].trim().isEmpty() ? null : LocalDate.parse(parts[6].trim());
        LocalDateTime createdDate = LocalDateTime.parse(parts[7].trim());
        LocalDateTime completedDate = parts[8].trim().isEmpty() ? null : LocalDateTime.parse(parts[8].trim());

        return new Task(id, title, description, priority, category, status, dueDate, createdDate, completedDate);
    }

    // Escape pipe characters and newlines inside free-text fields so they can't break the format
    private String escape(String value) {
        if (value == null) return "";
        return value.replace("|", "/").replace("\n", " ").replace("\r", " ");
    }

    private String unescape(String value) {
        return value;
    }
}
