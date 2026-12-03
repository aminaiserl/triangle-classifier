package com.bms.triangle.cli;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts raw command-line arguments into side lengths.
 *
 * <p>The parser only checks that the input is syntactically valid: exactly three arguments, each a
 * decimal number. Whether those numbers form a triangle (e.g. positivity) is the domain's concern.
 */
final class InputParser {

    static final int EXPECTED_ARGUMENT_COUNT = 3;

    /**
     * Upper bound on the decimal exponent of an accepted number. {@link BigDecimal} arithmetic is
     * exact, so adding e.g. {@code 1e50000000} and {@code 1e-50000000} would need a 100-million-digit
     * result and effectively hang. Real-world inputs are nowhere near this limit.
     */
    static final int MAX_ABSOLUTE_SCALE = 1_000;

    private InputParser() {
    }

    /**
     * @throws IllegalArgumentException if the argument count is wrong or an argument is not a
     *                                  decimal number in the supported range
     */
    static List<BigDecimal> parse(String[] args) {
        if (args.length != EXPECTED_ARGUMENT_COUNT) {
            throw new IllegalArgumentException(
                    "Expected exactly " + EXPECTED_ARGUMENT_COUNT + " side lengths, but got " + args.length);
        }
        List<BigDecimal> sides = new ArrayList<>(EXPECTED_ARGUMENT_COUNT);
        for (String arg : args) {
            sides.add(parseSide(arg));
        }
        return List.copyOf(sides);
    }

    private static BigDecimal parseSide(String raw) {
        String trimmed = raw.strip();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Side length must not be blank");
        }
        BigDecimal value;
        try {
            value = new BigDecimal(trimmed);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + trimmed + "' is not a valid number", e);
        }
        if (Math.abs((long) value.scale()) > MAX_ABSOLUTE_SCALE) {
            throw new IllegalArgumentException("'" + trimmed + "' is outside the supported range");
        }
        return value;
    }
}
