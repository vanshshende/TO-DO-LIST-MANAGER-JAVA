package utility;

import exception.InvalidTaskDataException;
import model.TaskCategory;
import model.TaskPriority;
import model.TaskStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Centralized validation for all user input.
 * Keeping validation logic here avoids duplicating checks
 * across the console menu and the service layer.
 */
public class InputValidator {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Validates that a title is not null/empty and within a reasonable length. */
    public static String validateTitle(String title) throws InvalidTaskDataException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskDataException("Task title cannot be empty.");
        }
        if (title.trim().length() > 100) {
            throw new InvalidTaskDataException("Task title cannot exceed 100 characters.");
        }
        return title.trim();
    }

    /**
     * Validates and parses a due date string in yyyy-MM-dd format.
     * An empty string is allowed and returns null (no due date).
     */
    public static LocalDate validateDate(String dateStr) throws InvalidTaskDataException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidTaskDataException("Invalid date format. Please use yyyy-MM-dd (e.g. 2026-08-15).");
        }
    }

    /** Validates that user input is a numeric menu choice within a valid range. */
    public static int validateMenuChoice(String input, int min, int max) throws InvalidTaskDataException {
        try {
            int choice = Integer.parseInt(input.trim());
            if (choice < min || choice > max) {
                throw new InvalidTaskDataException("Please enter a number between " + min + " and " + max + ".");
            }
            return choice;
        } catch (NumberFormatException e) {
            throw new InvalidTaskDataException("Invalid input. Please enter a valid number.");
        }
    }

    public static TaskPriority validatePriority(String input) throws InvalidTaskDataException {
        try {
            return TaskPriority.fromString(input);
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskDataException("Invalid priority. Choose from: LOW, MEDIUM, HIGH, CRITICAL.");
        }
    }

    public static TaskCategory validateCategory(String input) throws InvalidTaskDataException {
        try {
            return TaskCategory.fromString(input);
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskDataException("Invalid category. Choose from: PERSONAL, STUDY, WORK, HEALTH, SHOPPING, OTHER.");
        }
    }

    public static TaskStatus validateStatus(String input) throws InvalidTaskDataException {
        try {
            return TaskStatus.fromString(input);
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskDataException("Invalid status. Choose from: PENDING, IN_PROGRESS, COMPLETED.");
        }
    }
}
