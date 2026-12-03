package com.bms.triangle.cli;

import com.bms.triangle.application.ClassifyTriangle;
import com.bms.triangle.domain.Triangle;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class TriangleCli {

    public static final int EXIT_SUCCESS = 0;
    public static final int EXIT_INVALID_INPUT = 1;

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
        } catch (IllegalArgumentException invalidInput) {
            errorOutput.println("Error: " + invalidInput.getMessage());
            errorOutput.println(USAGE);
            return EXIT_INVALID_INPUT;
        }
    }

    private static String outputLabelFor(Triangle.Type type) {
        return switch (type) {
            case EQUILATERAL -> "Equilateral";
            case ISOSCELES -> "Isosceles";
            case SCALENE -> "Scalene";
        };
    }
}
