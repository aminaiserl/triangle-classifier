package com.bms.triangle.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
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

    @Test
    void interactive_promptsWithExpectedFormat_andClassifiesEachLineUntilExit() {
        int exitCode = runInteractive("3 3 3\n  5   5 8  \n\n3 4 5\nexit\n6 6 6\n");

        assertEquals(TriangleCli.EXIT_SUCCESS, exitCode);
        String prompt = TriangleCli.PROMPT;
        assertEquals(
                prompt + "Equilateral" + nl() + prompt + "Isosceles" + nl() + prompt + prompt + "Scalene" + nl() + prompt,
                standardOutput());
        assertEquals("", errorOutput());
    }

    @Test
    void interactive_reportsInvalidInput_andKeepsRunning() {
        int exitCode = runInteractive("1 2 3\n3 4 abc\n3 4\n0 4 5\n3 4 5\nQUIT\n");

        assertEquals(TriangleCli.EXIT_SUCCESS, exitCode);
        String prompt = TriangleCli.PROMPT;
        assertEquals(prompt.repeat(5) + "Scalene" + nl() + prompt, standardOutput());
        String[] errors = errorOutput().split(System.lineSeparator());
        assertEquals(4, errors.length, errorOutput());
        assertTrue(errors[0].startsWith("Error: ") && errors[0].contains("do not form a triangle"), errors[0]);
        assertTrue(errors[1].contains("'abc' is not a valid number"), errors[1]);
        assertTrue(errors[2].contains("Expected exactly 3 side lengths, but got 2"), errors[2]);
        assertTrue(errors[3].contains("Side a must be greater than zero"), errors[3]);
    }

    @Test
    void interactive_endsCleanlyAtEndOfInput() {
        int exitCode = runInteractive("3 3 3\n");

        assertEquals(TriangleCli.EXIT_SUCCESS, exitCode);
        assertEquals(TriangleCli.PROMPT + "Equilateral" + nl() + TriangleCli.PROMPT + nl(), standardOutput());
    }

    private int runInteractive(String input) {
        return cli.runInteractive(new BufferedReader(new StringReader(input)));
    }

    private static String nl() {
        return System.lineSeparator();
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
