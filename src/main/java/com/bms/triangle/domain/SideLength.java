package com.bms.triangle.domain;

import java.math.BigDecimal;
import java.util.Objects;

final class SideLength {

    private static final BigDecimal EXCLUSIVE_UPPER_BOUND = BigDecimal.ONE.scaleByPowerOfTen(1_001);
    private static final int MAX_DECIMAL_PLACES = 1_000;

    private final BigDecimal value;

    SideLength(BigDecimal value) {
        Objects.requireNonNull(value, "Side length must not be null");
        requireWithinSupportedRange(value);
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

    private static void requireWithinSupportedRange(BigDecimal value) {
        boolean tooLarge = value.abs().compareTo(EXCLUSIVE_UPPER_BOUND) >= 0;
        boolean tooManyDecimalPlaces = value.stripTrailingZeros().scale() > MAX_DECIMAL_PLACES;
        if (tooLarge || tooManyDecimalPlaces) {
            throw new InvalidSideLengthException("is outside the supported range: " + value);
        }
    }

    private static void requireGreaterThanZero(BigDecimal value) {
        if (value.signum() <= 0) {
            throw new InvalidSideLengthException("must be greater than zero, but was " + value);
        }
    }
}
