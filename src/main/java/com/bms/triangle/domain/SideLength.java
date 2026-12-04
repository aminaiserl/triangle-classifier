package com.bms.triangle.domain;

import java.math.BigDecimal;
import java.util.Objects;

final class SideLength {

    private final BigDecimal value;

    SideLength(BigDecimal value) {
        Objects.requireNonNull(value, "Side length must not be null");
        requireGreaterThanZero(value);
        this.value = value;
    }

    BigDecimal getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SideLength otherSideLength && value.compareTo(otherSideLength.value) == 0;
    }

    @Override
    public int hashCode() {
        return value.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }

    private static void requireGreaterThanZero(BigDecimal value) {
        if (value.signum() <= 0) {
            throw new InvalidSideLengthException("must be greater than zero, but was " + value);
        }
    }
}
