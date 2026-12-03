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

    private final ByteArrayOutputStream capturedStandardOutput = new ByteArrayOutputStream();
    private final ByteArrayOutputStream capturedErrorOutput = new ByteArrayOutputStream();
    private final TriangleCli cli = new TriangleCli(
            new PrintStream(capturedStandardOutput, true, StandardCharsets.UTF_8),
            new PrintStream(capturedErrorOutput, true, StandardCharsets.UTF_8));

    private String standardOutput() {
        return capturedStandardOutput.toString(StandardCharsets.UTF_8);
    }

    private String errorOutput() {
        return capturedErrorOutput.toString(StandardCharsets.UTF_8);
    }

    @ParameterizedTest(name = "[{index}] {0} {1} {2} -> {3}")
    @CsvSource({
            "3, 3, 3, Equilateral",
            "2.0, 2.00, 2, Equilateral",
            "5, 5, 8, Isosceles",
            "3, 4, 5, Scalene",
    })
    void printsExactClassificationToStandardOutput_andExitsWithZero(
            String sideA, String sideB, String sideC, String expectedClassification) {
        int exitCode = cli.run(new String[]{sideA, sideB, sideC});

        assertEquals(TriangleCli.EXIT_SUCCESS, exitCode);
        assertEquals(expectedClassification + System.lineSeparator(), standardOutput());
        assertEquals("", errorOutput());
    }

    @ParameterizedTest(name = "[{index}] {0} {1} {2}")
    @CsvSource({
            "3, 4, abc, 'abc' is not a valid number",
            "0, 4, 5, Side a must be greater than zero, but was 0",
            "3, -4, 5, Side b must be greater than zero, but was -4",
            "1, 2, 3, do not form a triangle",
    })
    void reportsInvalidSideLengthOnErrorOutput_andExitsWithNonZero(
            String sideA, String sideB, String sideC, String expectedErrorMessage) {
        assertRejectedWithMessage(new String[]{sideA, sideB, sideC}, expectedErrorMessage);
    }

    @Test
    void reportsMissingArguments() {
        assertRejectedWithMessage(new String[]{}, "Expected exactly 3 side lengths, but got 0");
    }

    @Test
    void reportsTooManyArguments() {
        assertRejectedWithMessage(new String[]{"1", "2", "3", "4"}, "Expected exactly 3 side lengths, but got 4");
    }

    private void assertRejectedWithMessage(String[] arguments, String expectedErrorMessage) {
        int exitCode = cli.run(arguments);

        assertEquals(TriangleCli.EXIT_INVALID_INPUT, exitCode);
        assertEquals("", standardOutput(), "nothing should be written to standard output on error");
        assertTrue(errorOutput().startsWith("Error: "), errorOutput());
        assertTrue(errorOutput().contains(expectedErrorMessage), errorOutput());
        assertTrue(errorOutput().contains(TriangleCli.USAGE), errorOutput());
    }
}
