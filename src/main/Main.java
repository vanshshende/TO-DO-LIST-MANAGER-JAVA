package main;

import exception.InvalidTaskDataException;
import exception.TaskNotFoundException;
import model.*;
import repository.FileTaskRepository;
import service.TaskService;
import utility.InputValidator;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the To-Do List Manager with Local Storage.
 * Handles the main menu loop, user input, and delegates all business
 * logic to TaskService.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final String DATA_FILE = "data/tasks.dat";
    private static TaskService taskService;

    public static void main(String[] args) {
        System.out.println("=======================================================");
        System.out.println("   TO-DO LIST MANAGER WITH LOCAL STORAGE (Java, OOP)");
        System.out.println("=======================================================");

        FileTaskRepository repository = new FileTaskRepository(DATA_FILE);
        taskService = new TaskService(repository);

        System.out.println("Loaded " + taskService.getAllTasks().size() + " saved task(s) from local storage.\n");

        boolean running = true;
        while (running) {
            printMenu();
            String choiceInput = scanner.nextLine();
            try {
                int choice = InputValidator.validateMenuChoice(choiceInput, 0, 11);
                switch (choice) {
                    case 1 -> addTask();
                    case 2 -> viewAllTasks();
                    case 3 -> updateTask();
                    case 4 -> deleteTask();
                    case 5 -> markCompleted();
                    case 6 -> markPending();
                    case 7 -> searchTasks();
                    case 8 -> filterTasks();
                    case 9 -> sortTasks();
                    case 10 -> showOverdueTasks();
                    case 11 -> System.out.println(taskService.generateSummary());
                    case 0 -> {
                        System.out.println("Saving tasks and exiting. Goodbye!");
                        running = false;
                    }
                }
            } catch (InvalidTaskDataException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("---------------------- MAIN MENU ----------------------");
        System.out.println(" 1. Add Task");
        System.out.println(" 2. View All Tasks");
        System.out.println(" 3. Update Task");
        System.out.println(" 4. Delete Task");
        System.out.println(" 5. Mark Task Completed");
        System.out.println(" 6. Mark Task Pending");
        System.out.println(" 7. Search Task by Title");
        System.out.println(" 8. Filter Tasks (Status / Priority / Category)");
        System.out.println(" 9. Sort Tasks (Due Date / Priority)");
        System.out.println("10. View Overdue Tasks");
        System.out.println("11. Task Summary");
        System.out.println(" 0. Exit");
        System.out.println("---------------------------------------------------------");
        System.out.print("Enter your choice: ");
    }

    private static void addTask() throws InvalidTaskDataException {
        System.out.print("Enter title: ");
        String title = InputValidator.validateTitle(scanner.nextLine());

        System.out.print("Enter description (optional): ");
        String description = scanner.nextLine();

        System.out.print("Enter priority (LOW/MEDIUM/HIGH/CRITICAL): ");
        TaskPriority priority = InputValidator.validatePriority(scanner.nextLine());

        System.out.print("Enter category (PERSONAL/STUDY/WORK/HEALTH/SHOPPING/OTHER): ");
        TaskCategory category = InputValidator.validateCategory(scanner.nextLine());

        System.out.print("Enter due date (yyyy-MM-dd, or leave blank): ");
        LocalDate dueDate = InputValidator.validateDate(scanner.nextLine());

        Task task = taskService.addTask(title, description, priority, category, dueDate);
        System.out.println("Task added successfully with ID: " + task.getId());
    }

    private static void viewAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found. Add your first task!");
            return;
        }
        System.out.println("Total tasks: " + tasks.size());
        for (Task t : tasks) {
            System.out.println(t);
        }
    }

    private static void updateTask() throws InvalidTaskDataException {
        try {
            int id = readTaskId();
            Task existing = taskService.getTaskById(id);
            System.out.println("Current details:\n" + existing.toDetailedString());

            System.out.print("Enter new title: ");
            String title = InputValidator.validateTitle(scanner.nextLine());

            System.out.print("Enter new description: ");
            String description = scanner.nextLine();

            System.out.print("Enter new priority (LOW/MEDIUM/HIGH/CRITICAL): ");
            TaskPriority priority = InputValidator.validatePriority(scanner.nextLine());

            System.out.print("Enter new category (PERSONAL/STUDY/WORK/HEALTH/SHOPPING/OTHER): ");
            TaskCategory category = InputValidator.validateCategory(scanner.nextLine());

            System.out.print("Enter new due date (yyyy-MM-dd, or leave blank): ");
            LocalDate dueDate = InputValidator.validateDate(scanner.nextLine());

            taskService.updateTask(id, title, description, priority, category, dueDate);
            System.out.println("Task updated successfully.");
        } catch (TaskNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deleteTask() {
        try {
            int id = readTaskId();
            taskService.deleteTask(id);
            System.out.println("Task deleted successfully.");
        } catch (TaskNotFoundException | InvalidTaskDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void markCompleted() {
        try {
            int id = readTaskId();
            taskService.markCompleted(id);
            System.out.println("Task marked as COMPLETED.");
        } catch (TaskNotFoundException | InvalidTaskDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void markPending() {
        try {
            int id = readTaskId();
            taskService.markPending(id);
            System.out.println("Task marked as PENDING.");
        } catch (TaskNotFoundException | InvalidTaskDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchTasks() {
        System.out.print("Enter keyword to search in title: ");
        String keyword = scanner.nextLine();
        List<Task> results = taskService.searchByTitle(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching tasks found.");
        } else {
            results.forEach(System.out::println);
        }
    }

    private static void filterTasks() throws InvalidTaskDataException {
        System.out.println("Filter by: 1. Status  2. Priority  3. Category");
        int choice = InputValidator.validateMenuChoice(scanner.nextLine(), 1, 3);
        List<Task> results;
        switch (choice) {
            case 1 -> {
                System.out.print("Enter status (PENDING/IN_PROGRESS/COMPLETED): ");
                TaskStatus status = InputValidator.validateStatus(scanner.nextLine());
                results = taskService.filterByStatus(status);
            }
            case 2 -> {
                System.out.print("Enter priority (LOW/MEDIUM/HIGH/CRITICAL): ");
                TaskPriority priority = InputValidator.validatePriority(scanner.nextLine());
                results = taskService.filterByPriority(priority);
            }
            default -> {
                System.out.print("Enter category (PERSONAL/STUDY/WORK/HEALTH/SHOPPING/OTHER): ");
                TaskCategory category = InputValidator.validateCategory(scanner.nextLine());
                results = taskService.filterByCategory(category);
            }
        }
        if (results.isEmpty()) {
            System.out.println("No tasks matched the filter.");
        } else {
            results.forEach(System.out::println);
        }
    }

    private static void sortTasks() throws InvalidTaskDataException {
        System.out.println("Sort by: 1. Due Date  2. Priority");
        int choice = InputValidator.validateMenuChoice(scanner.nextLine(), 1, 2);
        List<Task> sorted = (choice == 1) ? taskService.sortByDueDate() : taskService.sortByPriority();
        sorted.forEach(System.out::println);
    }

    private static void showOverdueTasks() {
        List<Task> overdue = taskService.getOverdueTasks();
        if (overdue.isEmpty()) {
            System.out.println("No overdue tasks. You're on track!");
        } else {
            overdue.forEach(System.out::println);
        }
    }

    private static int readTaskId() throws InvalidTaskDataException {
        System.out.print("Enter Task ID: ");
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new InvalidTaskDataException("Task ID must be a number.");
        }
    }
}
