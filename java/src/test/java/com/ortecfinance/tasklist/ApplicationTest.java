package com.ortecfinance.tasklist;

import org.junit.jupiter.api.*;

import java.io.*;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    public static final String PROMPT = "> ";
    private final PipedOutputStream inStream = new PipedOutputStream();
    private final PrintWriter inWriter = new PrintWriter(inStream, true);

    private final PipedInputStream outStream = new PipedInputStream();
    private final BufferedReader outReader = new BufferedReader(new InputStreamReader(outStream));

    private Thread applicationThread;

    public ApplicationTest() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(new PipedInputStream(inStream)));
        PrintWriter out = new PrintWriter(new PipedOutputStream(outStream), true);
        Clock fixedClock = Clock.fixed(
                Instant.parse("2024-11-25T10:15:30Z"),
                ZoneId.systemDefault()
        );
        TaskList taskList = new TaskList(in, out, new TaskService(fixedClock));
        applicationThread = new Thread(taskList);
    }

    @BeforeEach
    public void start_the_application() throws IOException {
        applicationThread.start();
        readLines("Welcome to TaskList! Type 'help' for available commands.");
    }

    @AfterEach
    public void kill_the_application() throws IOException, InterruptedException {
        if (!stillRunning()) {
            return;
        }

        Thread.sleep(1000);
        if (!stillRunning()) {
            return;
        }

        applicationThread.interrupt();
        throw new IllegalStateException("The application is still running.");
    }

    @Test
    void it_works() throws IOException {
        execute("show");

        execute("add project secrets");
        execute("add task secrets Eat more donuts.");
        execute("add task secrets Destroy all humans.");

        execute("show");
        readLines(
            "secrets",
            "    [ ] 1: Eat more donuts.",
            "    [ ] 2: Destroy all humans.",
            ""
        );

        execute("add project training");
        execute("add task training Four Elements of Simple Design");
        execute("add task training SOLID");
        execute("add task training Coupling and Cohesion");
        execute("add task training Primitive Obsession");
        execute("add task training Outside-In TDD");
        execute("add task training Interaction-Driven Design");

        execute("check 1");
        execute("check 3");
        execute("check 5");
        execute("check 6");

        execute("show");
        readLines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [x] 3: Four Elements of Simple Design",
                "    [ ] 4: SOLID",
                "    [x] 5: Coupling and Cohesion",
                "    [x] 6: Primitive Obsession",
                "    [ ] 7: Outside-In TDD",
                "    [ ] 8: Interaction-Driven Design",
                ""
        );

        execute("quit");
    }

    @Test
    void deadline_checks_parsing() throws IOException {
        execute("add project secrets");
        execute("add task secrets Eat more donuts.");
        execute("deadline 1 abcd");
        readLines("Cannot parse date: abcd");
        execute("quit");
    }

    @Test
    void today_works() throws IOException {
        execute("add project secrets");
        execute("add task secrets Eat more donuts.");
        execute("add task secrets Destroy all humans.");

        execute("add project training");
        execute("add task training Four Elements of Simple Design");
        execute("add task training SOLID");

        execute("add project dontInclude");
        execute("add task dontInclude ignoreThisTask");
        execute("add task dontInclude taskWithNoDeadline");

        execute("deadline 1 25-11-2024");
        execute("deadline 2 25-11-2025");

        execute("deadline 3 25-12-2024");
        execute("deadline 4 25-11-2024");

        execute("deadline 5 23-11-2024");

        execute("today");

        readLines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "",
                "training",
                "    [ ] 4: SOLID",
                ""
        );
        execute("quit");

    }

    private void execute(String command) throws IOException {
        read(PROMPT);
        write(command);
    }

    @Test
    void viewByDeadlineWorks() throws IOException{
        execute("add project secrets");
        execute("add project vacation");

        execute("add task secrets SecretOne");
        execute("add task secrets SecretTwo");

        execute("deadline 1 23-11-2023");
        execute("view-by-deadline");
        readLines(
                "23-11-2023:",
                "    secrets:",
                "        [ ] 1: SecretOne",
                "No deadline:",
                "    secrets:",
                "        [ ] 2: SecretTwo"
        );

        execute("add task vacation go to the beach");
        execute("add task vacation go surfing");
        execute("deadline 3 21-11-2023");
        execute("deadline 4 23-11-2023");
        execute("view-by-deadline");
        readLines(
                "21-11-2023:",
                "    vacation:",
                "        [ ] 3: go to the beach",
                "23-11-2023:",
                "    secrets:",
                "        [ ] 1: SecretOne",
                "    vacation:",
                "        [ ] 4: go surfing",
                "No deadline:",
                "    secrets:",
                "        [ ] 2: SecretTwo"
        );
        execute("quit");
    }

    private void read(String expectedOutput) throws IOException {
        int length = expectedOutput.length();
        char[] buffer = new char[length];
        outReader.read(buffer, 0, length);
        assertThat(String.valueOf(buffer), is(expectedOutput));
    }

    private void readLines(String... expectedOutput) throws IOException {
        for (String line : expectedOutput) {
            read(line + lineSeparator());
        }
    }

    private void write(String input) {
        inWriter.println(input);
    }

    private boolean stillRunning() {
        return applicationThread != null && applicationThread.isAlive();
    }
}
