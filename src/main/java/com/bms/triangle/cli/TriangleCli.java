package com.bms.triangle.cli;

import com.bms.triangle.application.ClassifyTriangle;
import com.bms.triangle.domain.InvalidTriangleException;
import com.bms.triangle.domain.Triangle;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class TriangleCli {

    public static final int EXIT_SUCCESS = 0;
    public static final int EXIT_INVALID_ARGUMENTS = 2;
    public static final int EXIT_INVALID_TRIANGLE = 3;

    static final String USAGE = "Usage: triangle-classifier <side-a> <side-b> <side-c>";

    private final PrintStream standardOutput;
    private final PrintStream errorOutput;

    public TriangleCli(PrintStream standardOutput, PrintStream errorOutput) {
        this.standardOutput = Objects.requireNonNull(standardOutput, "standardOutput must not be null");
        this.errorOutput = Objects.requireNonNull(errorOutput, "errorOutput must not be null");
    }

    public int run(String[] arguments) {
        try {
            List<BigDecimal> sideLengths = SideLengthParser.parse(arguments);
            Triangle.Type type = ClassifyTriangle.classify(sideLengths.get(0), sideLengths.get(1), sideLengths.get(2));
            standardOutput.println(outputLabelFor(type));
            return EXIT_SUCCESS;
        } catch (InvalidArgumentsException invalidArguments) {
            return reportError(invalidArguments.getMessage(), EXIT_INVALID_ARGUMENTS);
        } catch (InvalidTriangleException invalidTriangle) {
            return reportError(invalidTriangle.getMessage(), EXIT_INVALID_TRIANGLE);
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
