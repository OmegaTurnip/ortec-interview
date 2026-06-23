package com.ortecfinance.tasklist;
import com.ortecfinance.tasklist.dto.DeadlineByProject;
import com.ortecfinance.tasklist.dto.TaskView;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class RESTSystemTest {

    @Autowired
    TestRestTemplate restTemplate;

    @Test
    @Order(1)
    void shouldCreateProject() {
        ResponseEntity<Void> response =
                restTemplate.postForEntity(
                        "/projects",
                        "secrets",
                        Void.class
                );
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    @Order(2)
    void shouldReturnConflictWhenProjectAlreadyExists() {

        ResponseEntity<Void> response =
                restTemplate.postForEntity(
                        "/projects",
                        "secrets",
                        Void.class
                );

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    @Order(3)
    void shouldReturnCreatedProject() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/projects",
                Map.class
        );
        assertTrue(response.getBody().containsKey("secrets"), "Response body was: " + response.getBody());

    }

    @Test
    @Order(4)
    void shouldAddTaskToProject() {
        ResponseEntity<Void> response = restTemplate.postForEntity(
                "/projects/secrets/tasks",
                "Eat more donuts",
                Void.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    @Order(5)
    void shouldReturnNotFoundWhenProjectDoesNotExist() {

        ResponseEntity<Void> response = restTemplate.postForEntity(
                "/projects/unknown/tasks",
                "Some task",
                Void.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @Order(6)
    void shouldSetDeadlineForTask() {

        ResponseEntity<Void> response = restTemplate.exchange(
                "/projects/tasks/1/deadline?deadline=25-11-2024",
                HttpMethod.PUT,
                null,
                Void.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @Order(7)
    void shouldReturnBadRequestForInvalidDeadline() {

        ResponseEntity<Void> response = restTemplate.exchange(
                "/projects/tasks/1/deadline?deadline=abcd",
                HttpMethod.PUT,
                null,
                Void.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @Order(8)
    void shouldViewTasksByDeadline() {

        ResponseEntity<DeadlineByProject> response =
                restTemplate.getForEntity(
                        "/projects/view_by_deadline",
                        DeadlineByProject.class
                );
        DeadlineByProject body = response.getBody();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        LocalDate testDate = LocalDate.of(2024, 11, 25);
        assertTrue(body.grouped().containsKey(testDate));
        assertTrue(body.grouped().get(testDate).containsKey("secrets"));
    }

}
