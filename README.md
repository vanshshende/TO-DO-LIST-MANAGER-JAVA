# To-Do List Manager with Local Storage (Java)

A console-based task management application built in core Java, demonstrating
Object-Oriented Programming, Collections, file handling, and CRUD operations.
Tasks persist across application restarts using local file-based storage —
no database or internet connection required.

---

## Project Overview

This project is a full-featured task manager that lets a user create, view,
update, delete, complete, search, filter, and sort tasks entirely from the
terminal. Every change is saved immediately to a local file so that closing
and reopening the application restores the exact task list from before.

## Problem Statement

Manually tracking personal or work tasks across notes, chats, and memory is
error-prone and doesn't scale. This project solves that by giving users a
single, structured place to record tasks with priority, category, and due
dates — and by guaranteeing that data is never lost between sessions, even
without a server or database.

## Industry Relevance

Task and workflow management is a pattern used across many real products:

- Productivity apps (Todoist, TickTick, Microsoft To Do)
- Project management tools (Jira, Trello, Asana) at a larger scale
- Employee task/ticketing systems
- Student assignment and deadline trackers
- Team workflow and collaboration platforms

Building this project demonstrates skills directly transferable to backend
and full-stack roles: data modeling, CRUD design, persistence, validation,
and clean OOP architecture. Java remains a top choice for enterprise backend
systems, and the same task/record-management patterns shown here extend
naturally to databases, REST APIs, and cloud/AI-integrated systems.

## Java Concepts Used

| Concept | Where it's used |
|---|---|
| Classes & Objects | `Task`, `TaskService`, `FileTaskRepository` |
| Encapsulation | Private fields with controlled getters/setters in `Task` |
| Constructors | Overloaded constructors in `Task` (new task vs. reconstructed from file) |
| Enums | `TaskPriority`, `TaskStatus`, `TaskCategory` |
| Collections (ArrayList) | In-memory task list in `TaskService` |
| Comparator & Sorting | Sort by due date / priority in `TaskService` |
| File Handling | `FileTaskRepository` reads/writes `data/tasks.dat` |
| Date & Time API | `LocalDate`, `LocalDateTime` for due/created/completed dates |
| Exception Handling | Custom checked exceptions: `TaskNotFoundException`, `InvalidTaskDataException` |
| Input Validation | Centralized in `InputValidator` |
| CRUD Operations | Full Create/Read/Update/Delete flow in `TaskService` |
| Streams | Used for summary counts (`generateSummary()`) |

## Features

**Mandatory**
- Main menu, add / view / update / delete task
- Mark task completed / pending
- Auto-generated unique task IDs
- Save tasks locally, auto-load on startup
- Safe exit

**Recommended (implemented)**
- Priorities: LOW, MEDIUM, HIGH, CRITICAL
- Statuses: PENDING, IN_PROGRESS, COMPLETED
- Categories: PERSONAL, STUDY, WORK, HEALTH, SHOPPING, OTHER
- Due-date validation (`yyyy-MM-dd`)
- Overdue task detection
- Search by title
- Filter by status / priority / category
- Sort by due date / priority
- Task summary report

## Task Lifecycle

```
Application Start
      |
Load Saved Tasks (data/tasks.dat)
      |
Display Main Menu
      |
Add / View / Update / Complete / Delete Task
      |
Save Updated Tasks (after every change)
      |
Exit Application
      |
Reload Data Automatically on Next Run
```

## Architecture

```
Main.java  (console I/O, menu loop)
    |
    v
TaskService.java  (business logic: CRUD, search, filter, sort, summary)
    |
    v
FileTaskRepository.java  (local storage: read/write data/tasks.dat)
    |
    v
Task.java  (model, uses TaskPriority / TaskStatus / TaskCategory enums)

InputValidator.java is used by Main.java to validate all raw user input
before it reaches the service layer.

TaskNotFoundException / InvalidTaskDataException are thrown by the
service/validation layers and handled in Main.java.
```

## Folder Structure

```
ToDoListManager/
│
├── src/
│   ├── model/
│   │   ├── Task.java
│   │   ├── TaskPriority.java
│   │   ├── TaskStatus.java
│   │   └── TaskCategory.java
│   ├── service/
│   │   └── TaskService.java
│   ├── repository/
│   │   └── FileTaskRepository.java
│   ├── utility/
│   │   └── InputValidator.java
│   ├── exception/
│   │   ├── TaskNotFoundException.java
│   │   └── InvalidTaskDataException.java
│   └── main/
│       └── Main.java
├── data/
│   └── tasks.dat        <- local storage file (sample data included)
├── screenshots/          <- put your proof screenshots here
├── docs/                 <- extra notes / diagrams (optional)
├── README.md
└── .gitignore
```

## Local Storage Approach

Tasks are saved to `data/tasks.dat` as **plain delimited text** (one task
per line, pipe-separated fields), not JSON or Java serialization.

**Why this approach was chosen:**
- Zero external dependencies — compiles and runs with plain `javac`/`java`,
  no Maven/Gradle or third-party JSON library required.
- Human-readable — you can open the file and see exactly what "local
  storage" means, which is great for screenshots and interviews.
- Resilient — a corrupted or malformed line is skipped with a warning
  instead of crashing the whole file (unlike binary serialization, where
  one bad byte can make the entire file unreadable).
- File and parent folder are created automatically if missing.

## How to Run

### A. Command Line

```bash
# From the project root folder
cd ToDoListManager

# Compile all source files into an 'out' directory
javac -d out $(find src -name "*.java")

# Run the application
java -cp out main.Main
```

> Note: `data/tasks.dat` is read/written using a **relative path**, so
> always run the `java` command from the `ToDoListManager` project root
> folder (not from inside `out/`).

### B. VS Code

1. Install the **Extension Pack for Java** (Microsoft) from the Extensions
   marketplace.
2. Open the `ToDoListManager` folder in VS Code (`File > Open Folder`).
3. VS Code will detect `src/main/Main.java`. Open it and click **Run**
   above the `main` method (or press `Ctrl+F5` / `F5`).
4. The integrated terminal will show the console menu — interact with it
   there.

### C. IntelliJ IDEA

1. `File > New > Project from Existing Sources` → select the
   `ToDoListManager` folder.
2. Mark the `src` folder as **Sources Root** (right-click `src` →
   `Mark Directory as` → `Sources Root`).
3. Open `src/main/Main.java` and click the green **Run** arrow next to
   `public static void main`.

### D. Eclipse

1. `File > New > Java Project` → name it `ToDoListManager` → uncheck
   "Use default location" if needed, or create the project then copy the
   `src` contents in.
2. Right-click the project → `Import` → `File System` → point to the
   `src` folder from this repo (or just copy the packages in directly).
3. Right-click `Main.java` → `Run As` → `Java Application`.

### Sample Main Menu

```
=======================================================
   TO-DO LIST MANAGER WITH LOCAL STORAGE (Java, OOP)
=======================================================
Loaded 5 saved task(s) from local storage.

---------------------- MAIN MENU ----------------------
 1. Add Task
 2. View All Tasks
 3. Update Task
 4. Delete Task
 5. Mark Task Completed
 6. Mark Task Pending
 7. Search Task by Title
 8. Filter Tasks (Status / Priority / Category)
 9. Sort Tasks (Due Date / Priority)
10. View Overdue Tasks
11. Task Summary
 0. Exit
---------------------------------------------------------
Enter your choice:
```

### Common Error Solutions

| Error | Cause | Fix |
|---|---|---|
| `error: package model does not exist` | Compiling a single file directly | Compile from project root using the full `javac -d out $(find src -name "*.java")` command |
| `NoClassDefFoundError` | Running with wrong classpath | Run `java -cp out main.Main` from the project root, not from inside `out/` |
| Task list is empty every run | Running from a different working directory | Always run from the `ToDoListManager` root so `data/tasks.dat` resolves correctly |
| `Invalid date format` | Date not in `yyyy-MM-dd` | Enter dates like `2026-08-15` |

## Testing

Manual test cases covered by design:

| # | Test Case | Expected Result |
|---|---|---|
| 1 | Add task with valid data | Task created with new unique ID |
| 2 | Add task with empty title | `InvalidTaskDataException` shown, no task created |
| 3 | Add task with invalid date | Error shown, prompts valid format |
| 4 | Update non-existent task ID | `TaskNotFoundException` shown |
| 5 | Delete a task | Task removed from list and file |
| 6 | Mark task completed | Status changes, completed date set |
| 7 | Filter by status/priority/category | Only matching tasks shown |
| 8 | Sort by priority | CRITICAL → HIGH → MEDIUM → LOW order |
| 9 | Sort by due date | Tasks without due dates sort last |
| 10 | Overdue detection | Pending tasks with past due dates flagged |
| 11 | Restart application | Previously saved tasks reload automatically |
| 12 | Delete `data/tasks.dat` and run | App starts empty, recreates the file automatically |
| 13 | Manually corrupt a line in `tasks.dat` | That line is skipped with a warning; rest of the data loads fine |

## Limitations

- Console-based only (no GUI in this version)
- Single-user, single local file (no multi-device sync)
- No reminders or recurring tasks

## Future Improvements

- Swing or JavaFX GUI
- JSON or SQLite storage
- Reminders and recurring tasks
- User login / multi-user support
- Cloud sync and calendar integration

## Learning Outcomes

Building this project reinforced: OOP design (encapsulation, enums,
composition), layered architecture (model/service/repository/utility),
Java file I/O, exception handling, input validation, and writing
maintainable, testable console applications — all directly relevant to
Java Developer, Backend Developer, and Software Engineer roles.

## Author

Add your name, GitHub profile link, and LinkedIn link here before publishing.

---

## Interview Preparation

**Q1: Explain your project.**
A console-based Java task manager where users can add, view, update,
delete, and complete tasks with fields like title, description, priority,
category, and due date. Every change is written to a local file
immediately, so all data survives an application restart. It's built with
a layered OOP architecture (model / service / repository / utility) and
uses custom checked exceptions and centralized input validation.

**Q2: What problem does this project solve?**
It gives a user a structured, always-available place to track tasks and
deadlines without needing a database or internet connection.

**Q3: Which Java concepts did you use?**
Classes/objects, encapsulation, constructors, enums, ArrayList, Comparator,
file handling, LocalDate/LocalDateTime, checked exceptions, input
validation, and CRUD operations.

**Q4: How did you implement local storage?**
Through `FileTaskRepository`, which reads/writes tasks to `data/tasks.dat`
as pipe-delimited text using `BufferedReader`/`BufferedWriter`. This avoids
any external JSON library while still being human-readable and durable.

**Q5: What CRUD operations are available?**
Create (add task), Read (view/search/filter), Update (edit fields or
status), Delete (remove task) — all implemented in `TaskService`.

**Q6: How did you generate unique task IDs?**
`TaskService` tracks the highest existing ID on load and increments from
there for every new task, so IDs stay unique even after deletions.

**Q7: How did you identify overdue tasks?**
`Task.isOverdue()` compares the task's due date to `LocalDate.now()` and
returns true only if the due date has passed and the task isn't completed.

**Q8: How did you implement sorting and filtering?**
Filtering uses simple loops over the in-memory list matching a field.
Sorting uses `Comparator.comparing()` — by due date (nulls pushed last via
`LocalDate.MAX`) and by priority (natural enum order, reversed so CRITICAL
comes first).

**Q9: What challenges did you face?**
Keeping IDs unique after deletions, validating dates safely, handling a
missing or corrupted storage file without crashing, and making sure the
service layer stayed independent of console I/O for testability.

**Q10: How can this project be improved further?**
Add a Swing/JavaFX GUI, JSON or SQLite storage, reminders, recurring
tasks, authentication, and cloud sync.
