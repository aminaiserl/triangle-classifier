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

    private static void assertOutsideSupportedRange(String value) {
        String problem = rejectionOf(value).getProblem();
        assertTrue(problem.startsWith("is outside the supported range"), problem);
    }

    @Nested
    class Validation {

        @ParameterizedTest
        @ValueSource(strings = {"1", "0.0001", "1000000000000", "1e1000", "9.99e1000", "1e-1000"})
        void acceptsPositiveValueWithinSupportedRange(String value) {
            assertDoesNotThrow(() -> sideLength(value));
        }

        @ParameterizedTest
        @ValueSource(strings = {"0", "0.0", "-1", "-0.0001"})
        void rejectsZeroOrNegativeValue(String value) {
            InvalidSideLengthException exception = rejectionOf(value);

            assertTrue(exception.getMessage().startsWith("Side length must be greater than zero"), exception.getMessage());
            assertTrue(exception.getProblem().startsWith("must be greater than zero"), exception.getProblem());
        }

        @ParameterizedTest
        @ValueSource(strings = {"1e1001", "1.5e1001", "1e-1001", "0.5e-1000", "-1e1001"})
        void rejectsValueOutsideSupportedRange_beforeCheckingItsSign(String value) {
            assertOutsideSupportedRange(value);
        }

        @Test
        void rejectsNull() {
            assertThrows(NullPointerException.class, () -> new SideLength(null));
        }
    }

    @Nested
    class SupportedRangeDependsOnValueNotNotation {

        @Test
        void largeNumberIsRejectedWhetherWrittenWithExponentOrInFull() {
            assertOutsideSupportedRange("1e1001");
            assertOutsideSupportedRange("1" + "0".repeat(1_001));
        }

        @Test
        void trailingZerosAfterDecimalPointDoNotCountAsDecimalPlaces() {
            assertDoesNotThrow(() -> sideLength("2." + "0".repeat(1_001)));
        }

        @Test
        void smallNumberIsAcceptedWhetherWrittenWithExponentOrInFull() {
            assertDoesNotThrow(() -> sideLength("1e-1000"));
            assertDoesNotThrow(() -> sideLength("0." + "0".repeat(999) + "1"));
        }
    }

    @Nested
    class ErrorMessages {

        @Test
        void staysShortForValueWrittenWithLargeExponent() {
            String message = rejectionOf("1e50000000").getMessage();

            assertTrue(message.length() < 100, () -> "message too long: " + message.length() + " characters");
        }

        @Test
        void isNoLongerThanTheValueAsWrittenPlusFixedText() {
            String longValue = "0." + "0".repeat(1_100) + "1";
            String message = rejectionOf(longValue).getMessage();

            assertTrue(message.length() < longValue.length() + 100,
                    () -> "message too long: " + message.length() + " characters");
        }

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
        void valuesThatDifferOnlyInDistantDecimalPlace_areNotEqual() {
            assertNotEquals(sideLength("1"), sideLength("1.0000000000000000000001"));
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
