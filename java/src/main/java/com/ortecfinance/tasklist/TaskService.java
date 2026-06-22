package com.ortecfinance.tasklist;

import com.ortecfinance.tasklist.dto.DeadlineByProject;
import com.ortecfinance.tasklist.dto.TaskView;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService {
    private final Map<String, List<Task>> tasks = new LinkedHashMap<>();
    private long lastId = 0;
    private final Clock clock;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public TaskService(Clock clock) {
        this.clock = clock;
    }

    public Map<String, List<TaskView>> show() {
        return tasks.entrySet().stream().collect(
                Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(task -> toView(task))
                                .toList(),
                        (a, b) -> a,
                        LinkedHashMap::new
                )
        );
    }
    public boolean check(String idString) {
        return setDone(idString, true);
    }
    public boolean uncheck(String idString) {
        return setDone(idString, false);
    }

    public boolean deadline(String idString, LocalDate deadline) {
        return getTask(idString)
                .map(task -> {
                    task.setDeadline(deadline);
                    return true;
                })
                .orElse(false);
    }

    public boolean addTask(String project, String description) {
        List<Task> projectTasks = tasks.get(project);
        if (projectTasks == null) {
            return false;
        }
        projectTasks.add(new Task(nextId(), description, false));
        return true;
    }

    private boolean setDone(String idString, boolean done) {
        return getTask(idString)
                .map(task -> {
                    task.setDone(done);
                    return true;
                })
                .orElse(false);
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
    public void addProject(String name) {
        tasks.put(name, new ArrayList<Task>());
    }

    public DeadlineByProject viewByDeadline() {
        Map<LocalDate, Map<String, List<TaskView>>> deadlineMaps = new TreeMap<>();
        Map<String, List<TaskView>> noDeadlines = new TreeMap<>(); // We use Treemap to sort projects by alphabetical order for easier testing
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                TaskView taskView = toView(task);
                task.getDeadline().ifPresentOrElse(
                        deadline -> deadlineMaps.computeIfAbsent(deadline, k -> new TreeMap<>())
                                .computeIfAbsent(project.getKey(), k -> new ArrayList<>()).add(taskView),
                        () -> noDeadlines.computeIfAbsent(project.getKey(), k -> new ArrayList<>()).add(taskView)
                );
            }
        }
        return new DeadlineByProject(deadlineMaps, noDeadlines);
    }

    public Map<String, List<TaskView>> today() {
        LocalDate today = LocalDate.now(clock);
        Map<String, List<TaskView>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                if (today.equals(task.getDeadline().orElse(null)))  {
                    result.computeIfAbsent(project.getKey(), s -> new ArrayList<>()).add(toView(task));
                }
            }
        }
        return result;
    }

    private TaskView toView(Task task) {
        return new TaskView(
                task.getId(),
                task.getDescription(),
                task.isDone()
        );
    }

    private long nextId() {
        return ++lastId;
    }


}