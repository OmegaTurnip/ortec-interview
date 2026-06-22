package com.ortecfinance.tasklist.dto;

import com.ortecfinance.tasklist.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DeadlineByProject(
        Map<LocalDate, Map<String, List<TaskView>>> grouped,
        Map<String, List<TaskView>> noDeadline
) {}
