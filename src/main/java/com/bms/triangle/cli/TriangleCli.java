package com.bms.triangle.cli;

import com.bms.triangle.application.ClassifyTriangle;
import com.bms.triangle.domain.InvalidTriangleException;
import com.bms.triangle.domain.Triangle;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class TriangleCli {

    public static final int EXIT_SUCCESS = 0;
    public static final int EXIT_INVALID_ARGUMENTS = 2;
    public static final int EXIT_INVALID_TRIANGLE = 3;

    static final String USAGE = "Usage: triangle-classifier [<side-a> <side-b> <side-c>]";
    static final String PROMPT = "Enter 3 side lengths separated by spaces, e.g. 3 4 5 (or 'exit' to quit): ";

    private static final Set<String> EXIT_COMMANDS = Set.of("exit", "quit");

    private final PrintStream standardOutput;
    private final PrintStream errorOutput;

    public TriangleCli(PrintStream standardOutput, PrintStream errorOutput) {
        this.standardOutput = Objects.requireNonNull(standardOutput, "standardOutput must not be null");
        this.errorOutput = Objects.requireNonNull(errorOutput, "errorOutput must not be null");
    }

    /**
     * Classifies one triangle given as command-line arguments and returns the process exit code.
     */
    public int run(String[] arguments) {
        try {
            standardOutput.println(classify(arguments));
            return EXIT_SUCCESS;
        } catch (InvalidArgumentsException invalidArguments) {
            return reportError(invalidArguments.getMessage(), EXIT_INVALID_ARGUMENTS);
        } catch (InvalidTriangleException invalidTriangle) {
            return reportError(invalidTriangle.getMessage(), EXIT_INVALID_TRIANGLE);
        }
    }

    /**
     * Keeps prompting for three side lengths and printing the classification until the user types
     * {@code exit} or {@code quit}, or the input ends. Invalid input is reported and the loop goes on.
     */
    public int runInteractive(BufferedReader input) {
        Objects.requireNonNull(input, "input must not be null");
        while (true) {
            standardOutput.print(PROMPT);
            standardOutput.flush();
            String line = readLine(input);
            if (line == null) {
                standardOutput.println();
                return EXIT_SUCCESS;
            }
            String command = line.strip();
            if (command.isEmpty()) {
                continue;
            }
            if (EXIT_COMMANDS.contains(command.toLowerCase(Locale.ROOT))) {
                return EXIT_SUCCESS;
            }
            try {
                standardOutput.println(classify(command.split("\\s+")));
            } catch (InvalidArgumentsException | InvalidTriangleException invalidInput) {
                errorOutput.println("Error: " + invalidInput.getMessage());
                errorOutput.flush();
            }
        }
    }

    private static String classify(String[] sides) {
        List<BigDecimal> sideLengths = SideLengthParser.parse(sides);
        Triangle.Type type = ClassifyTriangle.classify(sideLengths.get(0), sideLengths.get(1), sideLengths.get(2));
        return outputLabelFor(type);
    }

    private static String readLine(BufferedReader input) {
        try {
            return input.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read input", e);
        }
    }

    private int reportError(String message, int exitCode) {
        errorOutput.println("Error: " + message);
        errorOutput.println(USAGE);
        return exitCode;
    }

    private static String outputLabelFor(Triangle.Type type) {
        return switch (type) {
            case EQUILATERAL -> "Equilateral";
            case ISOSCELES -> "Isosceles";
            case SCALENE -> "Scalene";
        };
    }
}
