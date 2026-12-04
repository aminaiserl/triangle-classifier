package com.bms.triangle.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SideLengthTest {

    private static SideLength sideLength(String value) {
        return new SideLength(new BigDecimal(value));
    }

    private static InvalidSideLengthException rejectionOf(String value) {
        return assertThrows(InvalidSideLengthException.class, () -> sideLength(value));
    }

    @Nested
    class Validation {

        @ParameterizedTest
        @ValueSource(strings = {"1", "0.0001", "1000000000000"})
        void acceptsPositiveValue(String value) {
            assertDoesNotThrow(() -> sideLength(value));
        }

        @ParameterizedTest
        @ValueSource(strings = {"0", "0.0", "-1", "-0.0001"})
        void rejectsZeroOrNegativeValue(String value) {
            InvalidSideLengthException exception = rejectionOf(value);

            assertTrue(exception.getMessage().startsWith("Side length must be greater than zero"), exception.getMessage());
            assertTrue(exception.getProblem().startsWith("must be greater than zero"), exception.getProblem());
        }

        @Test
        void rejectsNull() {
            assertThrows(NullPointerException.class, () -> new SideLength(null));
        }
    }

    @Nested
    class ErrorMessages {

        @Test
        void showsValueInTheNotationItWasWritten() {
            assertTrue(rejectionOf("-4").getMessage().endsWith("but was -4"));
            assertTrue(rejectionOf("0.0").getMessage().endsWith("but was 0.0"));
        }
    }

    @Nested
    class Equality {

        @ParameterizedTest(name = "[{index}] {0} equals {1}")
        @CsvSource({"2, 2.00", "2, 20E-1", "200, 2E+2", "0.5, .50"})
        void valuesWithDifferentNotationButSameNumber_areEqualWithSameHashCode(String first, String second) {
            assertEquals(sideLength(first), sideLength(second));
            assertEquals(sideLength(first).hashCode(), sideLength(second).hashCode());
        }

        @Test
        void isNotEqualToNullOrToOtherTypes() {
            assertNotEquals(null, sideLength("2"));
            assertNotEquals(new BigDecimal("2"), sideLength("2"));
        }

        @Test
        void keepsValueExactlyAsSupplied() {
            assertEquals(new BigDecimal("2.00"), sideLength("2.00").getValue());
        }
    }
}
