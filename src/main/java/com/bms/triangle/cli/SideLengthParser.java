package com.bms.triangle.cli;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class SideLengthParser {

    static final int REQUIRED_SIDE_COUNT = 3;
    static final int MAX_ABSOLUTE_SCALE_FOR_FAST_EXACT_ARITHMETIC = 1_000;

    private SideLengthParser() {
    }

    static List<BigDecimal> parse(String[] arguments) {
        if (arguments.length != REQUIRED_SIDE_COUNT) {
            throw new IllegalArgumentException(
                    "Expected exactly " + REQUIRED_SIDE_COUNT + " side lengths, but got " + arguments.length);
        }
        List<BigDecimal> sideLengths = new ArrayList<>(REQUIRED_SIDE_COUNT);
        for (String argument : arguments) {
            sideLengths.add(parseSideLength(argument));
        }
        return List.copyOf(sideLengths);
    }

    private static BigDecimal parseSideLength(String argument) {
        String strippedArgument = argument.strip();
        if (strippedArgument.isEmpty()) {
            throw new IllegalArgumentException("Side length must not be blank");
        }
        BigDecimal sideLength = toBigDecimal(strippedArgument);
        if (exceedsSupportedScale(sideLength)) {
            throw new IllegalArgumentException("'" + strippedArgument + "' is outside the supported range");
        }
        return sideLength;
    }

    private static BigDecimal toBigDecimal(String number) {
        try {
            return new BigDecimal(number);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + number + "' is not a valid number", e);
        }
    }

    private static boolean exceedsSupportedScale(BigDecimal sideLength) {
        return Math.abs((long) sideLength.scale()) > MAX_ABSOLUTE_SCALE_FOR_FAST_EXACT_ARITHMETIC;
    }
}
