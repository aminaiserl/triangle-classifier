package com.bms.triangle.cli;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class SideLengthParser {

    static final int REQUIRED_SIDE_COUNT = 3;

    private SideLengthParser() {
    }

    static List<BigDecimal> parse(String[] arguments) {
        if (arguments.length != REQUIRED_SIDE_COUNT) {
            throw new InvalidArgumentsException(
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
            throw new InvalidArgumentsException("Side length must not be blank");
        }
        try {
            return new BigDecimal(strippedArgument);
        } catch (NumberFormatException e) {
            throw new InvalidArgumentsException("'" + strippedArgument + "' is not a valid number", e);
        }
    }
}
