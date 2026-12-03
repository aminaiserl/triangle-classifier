package com.bms.triangle.cli;

import com.bms.triangle.application.ClassifyTriangle;
import com.bms.triangle.domain.Triangle;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Command-line front end: parses arguments, runs the use case and reports the result.
 *
 * <p>Output streams are injected so the CLI can be tested without touching {@code System.out}.
 * The process is never terminated here; {@link #run} returns an exit code instead.
 */
public final class TriangleCli {

    public static final int EXIT_SUCCESS = 0;
    public static final int EXIT_INVALID_INPUT = 1;

    static final String USAGE = "Usage: triangle-classifier <side-a> <side-b> <side-c>";

    private final PrintStream out;
    private final PrintStream err;

    public TriangleCli(PrintStream out, PrintStream err) {
        this.out = Objects.requireNonNull(out, "out must not be null");
        this.err = Objects.requireNonNull(err, "err must not be null");
    }

    /** Runs the classifier and returns the process exit code. */
    public int run(String[] args) {
        try {
            List<BigDecimal> sides = InputParser.parse(args);
            Triangle.Type type = ClassifyTriangle.classify(sides.get(0), sides.get(1), sides.get(2));
            out.println(displayName(type));
            return EXIT_SUCCESS;
        } catch (IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            err.println(USAGE);
            return EXIT_INVALID_INPUT;
        }
    }

    static String displayName(Triangle.Type type) {
        return switch (type) {
            case EQUILATERAL -> "Equilateral";
            case ISOSCELES -> "Isosceles";
            case SCALENE -> "Scalene";
        };
    }
}
