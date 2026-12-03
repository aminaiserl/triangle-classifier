package com.bms.triangle.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriangleCliTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();
    private final TriangleCli cli = new TriangleCli(
            new PrintStream(out, true, StandardCharsets.UTF_8),
            new PrintStream(err, true, StandardCharsets.UTF_8));

    private String stdout() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String stderr() {
        return err.toString(StandardCharsets.UTF_8);
    }

    @ParameterizedTest(name = "[{index}] {0} {1} {2} -> {3}")
    @CsvSource({
            "3, 3, 3, Equilateral",
            "2.0, 2.00, 2, Equilateral",
            "5, 5, 8, Isosceles",
            "3, 4, 5, Scalene",
    })
    void printsExactClassificationToStdout_andExitsWithZero(String a, String b, String c, String expected) {
        int exitCode = cli.run(new String[]{a, b, c});

        assertEquals(TriangleCli.EXIT_SUCCESS, exitCode);
        assertEquals(expected + System.lineSeparator(), stdout());
        assertEquals("", stderr());
    }

    @ParameterizedTest(name = "[{index}] {0} {1} {2}")
    @CsvSource({
            "3, 4, abc, 'abc' is not a valid number",
            "0, 4, 5, Side a must be greater than zero, but was 0",
            "3, -4, 5, Side b must be greater than zero, but was -4",
            "1, 2, 3, do not form a triangle",
    })
    void reportsInvalidInputOnStderr_andExitsWithNonZero(String a, String b, String c, String expectedMessage) {
        assertInvalidInput(new String[]{a, b, c}, expectedMessage);
    }

    @Test
    void reportsWrongArgumentCount() {
        assertInvalidInput(new String[]{}, "Expected exactly 3 side lengths, but got 0");
        out.reset();
        err.reset();
        assertInvalidInput(new String[]{"1", "2", "3", "4"}, "Expected exactly 3 side lengths, but got 4");
    }

    private void assertInvalidInput(String[] args, String expectedMessage) {
        int exitCode = cli.run(args);

        assertEquals(TriangleCli.EXIT_INVALID_INPUT, exitCode);
        assertEquals("", stdout(), "nothing should be written to stdout on error");
        assertTrue(stderr().startsWith("Error: "), stderr());
        assertTrue(stderr().contains(expectedMessage), stderr());
        assertTrue(stderr().contains(TriangleCli.USAGE), stderr());
    }
}
