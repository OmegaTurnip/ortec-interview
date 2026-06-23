package com.ortecfinance.tasklist;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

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

}
