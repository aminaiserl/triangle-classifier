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

    @Test
    void reportsInvalidTriangle_andExitsWithInvalidTriangleCode() {
        assertRejected(new String[]{"1", "2", "3"}, "do not form a triangle", TriangleCli.EXIT_INVALID_TRIANGLE);
    }

    @Test
    void reportsInvalidArguments_andExitsWithInvalidArgumentsCode() {
        assertRejected(new String[]{"3", "4", "abc"}, "'abc' is not a valid number", TriangleCli.EXIT_INVALID_ARGUMENTS);
    }

    private void assertRejected(String[] arguments, String expectedErrorMessage, int expectedExitCode) {
        int exitCode = cli.run(arguments);

        assertEquals(expectedExitCode, exitCode);
        assertEquals("", standardOutput(), "nothing should be written to standard output on error");
        assertTrue(errorOutput().startsWith("Error: "), errorOutput());
        assertTrue(errorOutput().contains(expectedErrorMessage), errorOutput());
        assertTrue(errorOutput().contains(TriangleCli.USAGE), errorOutput());
    }
}
