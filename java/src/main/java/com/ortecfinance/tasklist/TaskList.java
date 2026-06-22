package com.ortecfinance.tasklist;

import com.ortecfinance.tasklist.dto.DeadlineByProject;
import com.ortecfinance.tasklist.dto.TaskView;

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

    private final TaskService taskService;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final BufferedReader in;
    private final PrintWriter out;

    public static void startConsole() {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out, new TaskService(Clock.systemDefaultZone())).run();
    }

    public TaskList(BufferedReader reader, PrintWriter writer, TaskService taskService) {
        this.in = reader;
        this.out = writer;
        this.taskService = taskService;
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
        DeadlineByProject dbp = taskService.viewByDeadline();
        for (Map.Entry<LocalDate, Map<String, List<TaskView>>> deadlineGroup : dbp.grouped().entrySet()) {
            LocalDate deadline = deadlineGroup.getKey();
            Map<String, List<TaskView>> deadlineTasks = deadlineGroup.getValue();
            out.println(deadline.format(DATE_FORMAT) + ":");
            for (Map.Entry<String, List<TaskView>> project : deadlineTasks.entrySet()) {
                out.printf("    %s:%n", project.getKey());
                for (TaskView taskView : project.getValue()) {
                    out.printf("        %s", taskViewString(taskView));
                }
            }
        }
        if (!dbp.noDeadline().isEmpty()) out.println("No deadline:");
        for (Map.Entry<String, List<TaskView>> project : dbp.noDeadline().entrySet()) {
            out.printf("    %s:%n", project.getKey());
            for (TaskView taskView : project.getValue()) {
                out.printf("        %s", taskViewString(taskView));
            }
        }
    }

    private void today() {
        Map<String, List<TaskView>> viewMap = taskService.today();
        for (Map.Entry<String, List<TaskView>> project : viewMap.entrySet()) {
            out.println(project.getKey());
            for (TaskView taskView : project.getValue()) {
                out.printf("    %s", taskViewString(taskView));
            }
            out.println();
        }
    }

    private void deadline(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String idString = subcommandRest[0];
        String date = subcommandRest[1];
        try {
            LocalDate deadline = LocalDate.parse(date, DATE_FORMAT);
            if (!taskService.deadline(idString, deadline)) {
                out.printf("Could not find a task with an ID of %s.", idString);
                out.println();
            }
        } catch (DateTimeParseException e) {
            out.printf("Cannot parse date: %s%n", e.getParsedString());
        }

    }

    private void show() {
        for (Map.Entry<String, List<TaskView>> project : taskService.show().entrySet()) {
            out.println(project.getKey());
            for (TaskView taskView : project.getValue()) {
                out.printf("    %s", taskViewString(taskView));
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
        taskService.addProject(name);
    }

    private void addTask(String project, String description) {
        if (!taskService.addTask(project, description)) {
            out.printf("Could not find a project with the name \"%s\".", project);
            out.println();
        }

    }

    private void check(String idString) {
        if (!taskService.check(idString)) {
            out.printf("Could not find a task with an ID of %s.", idString);
            out.println();
        }
    }

    private void uncheck(String idString) {
        if (!taskService.uncheck(idString)) {
            out.printf("Could not find a task with an ID of %s.", idString);
            out.println();
        }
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

    private String taskViewString(TaskView taskView) {
        return String.format(
                "[%c] %d: %s%n", (taskView.done() ? 'x' : ' '), taskView.id(), taskView.description()
        );
    }
}
