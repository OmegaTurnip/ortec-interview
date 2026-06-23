package com.ortecfinance.tasklist;

import com.ortecfinance.tasklist.dto.DeadlineByProject;
import com.ortecfinance.tasklist.dto.TaskView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects")
public class TaskController {

    private final TaskService taskService;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<Map<String, List<TaskView>>> getProjects() {
        return ResponseEntity.ok(taskService.show());
    }

    @PostMapping
    public ResponseEntity<Void> addProject(@RequestBody String project) {
        if (taskService.addProject(project)) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

    }

    @PostMapping("/{project_id}/tasks")
    public ResponseEntity<Void> createTaskForProject(@PathVariable("project_id") String projectId, @RequestBody String taskDescription) {
        if (taskService.addTask(projectId, taskDescription)) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/tasks/{task_id}/deadline")
    public ResponseEntity<Void> updateDeadlineForTask(@PathVariable("task_id") String taskId,
                                                      @RequestParam("deadline") String deadline) {
        LocalDate date;
        try {
             date = LocalDate.parse(deadline, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().build();
        }
        if (taskService.deadline(taskId, date)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }

    }
    @GetMapping("/view_by_deadline")
    public ResponseEntity<DeadlineByProject> viewByDeadline() {
        return ResponseEntity.ok(taskService.viewByDeadline());
    }
}
