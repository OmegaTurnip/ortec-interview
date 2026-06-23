package com.ortecfinance.tasklist;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

@Profile("!test")
@Component
public class CliRunner implements CommandLineRunner {

    private final ApplicationContext context;
    private final TaskService taskService;

    public CliRunner(ApplicationContext context, TaskService taskService) {
        this.context = context;
        this.taskService = taskService;
    }

    @Override
    public void run(String... args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out, taskService).run();
        SpringApplication.exit(context, () -> 0);
    }
}
