package com.ortecfinance.tasklist;

import com.ortecfinance.tasklist.dto.TaskView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/projects")
    public ResponseEntity<Map<String, List<TaskView>>> getProjects() {
        return ResponseEntity.ok(taskService.show());
    }

    @PostMapping("/projects")
    public ResponseEntity<Void> addProject(@RequestBody String project) {
        if (taskService.addProject(project)) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

    }
}
