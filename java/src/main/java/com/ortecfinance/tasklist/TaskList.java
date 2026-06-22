package com.ortecfinance.tasklist;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class TaskList implements Runnable {
    private static final String QUIT = "quit";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final Clock clock;

    private final Map<String, List<Task>> tasks = new LinkedHashMap<>();
    private final BufferedReader in;
    private final PrintWriter out;

    private long lastId = 0;

    public static void startConsole() {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out, Clock.systemDefaultZone()).run();
    }

    public TaskList(BufferedReader reader, PrintWriter writer, Clock clock) {
        this.in = reader;
        this.out = writer;
        this.clock = clock;
    }

    public void run() {
        out.println("Welcome to TaskList! Type 'help' for available commands.");
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                show();
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                check(commandRest[1]);
                break;
            case "uncheck":
                uncheck(commandRest[1]);
                break;
            case "help":
                help();
                break;
            case "deadline":
                deadline(commandRest[1]);
                break;
            case "today":
                today();
                break;
            case "view-by-deadline":
                viewByDeadline();
                break;
            default:
                error(command);
                break;
        }
    }
    private void viewByDeadline() {
        Map<LocalDate, Map<String, List<Task>>> deadlineMaps = new TreeMap<>();
        Map<String, List<Task>> noDeadlines = new TreeMap<>(); // We use Treemap to sort projects by alphabetical order for easier testing
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                task.getDeadline().ifPresentOrElse(
                        deadline -> deadlineMaps.computeIfAbsent(deadline, k -> new TreeMap<>())
                                .computeIfAbsent(project.getKey(), k -> new ArrayList<>()).add(task),
                        () -> noDeadlines.computeIfAbsent(project.getKey(), k -> new ArrayList<>()).add(task)
                );
            }
        }

        for (Map.Entry<LocalDate, Map<String, List<Task>>> deadlineGroup : deadlineMaps.entrySet()) {
            LocalDate deadline = deadlineGroup.getKey();
            Map<String, List<Task>> deadlineTasks = deadlineGroup.getValue();
            out.println(deadline.format(DATE_FORMAT) + ":");
            for (Map.Entry<String, List<Task>> project : deadlineTasks.entrySet()) {
                out.printf("    %s:%n", project.getKey());
                for (Task task : project.getValue()) {
                    out.printf("        [%c] %d: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
                }
            }
        }
        if (!noDeadlines.isEmpty()) out.println("No deadline:");
        for (Map.Entry<String, List<Task>> project : noDeadlines.entrySet()) {
            out.printf("    %s:%n", project.getKey());
            for (Task task : project.getValue()) {
                out.printf("        [%c] %d: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
            }
        }
    }

    private void today() {
        LocalDate today = LocalDate.now(clock);
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            boolean projectHasDeadlineToday = false;
            for (Task task : project.getValue()) {
                if (today.equals(task.getDeadline().orElse(null)))  {
                    if (!projectHasDeadlineToday) {
                        projectHasDeadlineToday = true;
                        out.println(project.getKey());
                    }
                    out.printf("    [%c] %d: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
                }
            }
            if (projectHasDeadlineToday) out.println();
        }
    }

    private void deadline(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String idString = subcommandRest[0];
        String date = subcommandRest[1];
        try {
            LocalDate deadline = LocalDate.parse(date, DATE_FORMAT);
            getTask(idString).ifPresentOrElse(task -> task.setDeadline(deadline),
                    () -> {
                        out.printf("Could not find a task with an ID of %s.", idString);
                        out.println();
                    });
        } catch (DateTimeParseException e) {
            out.printf("Cannot parse date: %s%n", e.getParsedString());
        }

    }

    private void show() {
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            out.println(project.getKey());
            for (Task task : project.getValue()) {
                out.printf("    [%c] %d: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
            }
            out.println();
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            addProject(subcommandRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            addTask(projectTask[0], projectTask[1]);
        }
    }

    private void addProject(String name) {
        tasks.put(name, new ArrayList<Task>());
    }

    private void addTask(String project, String description) {
        List<Task> projectTasks = tasks.get(project);
        if (projectTasks == null) {
            out.printf("Could not find a project with the name \"%s\".", project);
            out.println();
            return;
        }
        projectTasks.add(new Task(nextId(), description, false));
    }

    private void check(String idString) {
        setDone(idString, true);
    }

    private void uncheck(String idString) {
        setDone(idString, false);
    }

    private void setDone(String idString, boolean done) {
        getTask(idString).ifPresentOrElse(task -> task.setDone(done),
                () -> {
                    out.printf("Could not find a task with an ID of %s.", idString);
                    out.println();
                });
    }

    private Optional<Task> getTask(String idString) {
        int id = Integer.parseInt(idString);
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                if (task.getId() == id) {
                    return Optional.of(task);
                }
            }
        }
        return Optional.empty();
    }

    private void help() {
        out.println("Commands:");
        out.println("  show");
        out.println("  today");
        out.println("  view-by-deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <ID> <date>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    private long nextId() {
        return ++lastId;
    }
}
