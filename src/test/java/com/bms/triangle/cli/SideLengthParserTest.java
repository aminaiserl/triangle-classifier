package com.bms.triangle.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SideLengthParserTest {

    private static String errorMessageWhenParsing(String... arguments) {
        return assertThrows(IllegalArgumentException.class, () -> SideLengthParser.parse(arguments)).getMessage();
    }

    private static void assertNumericallyEqual(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "expected " + expected + " but was " + actual);
    }

    @Test
    void parsesIntegersAndDecimalsExactly() {
        assertEquals(
                List.of(new BigDecimal("3"), new BigDecimal("4.50"), new BigDecimal("0.1")),
                SideLengthParser.parse(new String[]{"3", "4.50", "0.1"}));
    }

    @Test
    void acceptsScientificLeadingDotAndExplicitlySignedNotation() {
        List<BigDecimal> sideLengths = SideLengthParser.parse(new String[]{"1E2", ".5", "+7"});

        assertNumericallyEqual("100", sideLengths.get(0));
        assertNumericallyEqual("0.5", sideLengths.get(1));
        assertNumericallyEqual("7", sideLengths.get(2));
    }

    @Test
    void leavesDomainValidationToTriangle_soZeroAndNegativeValuesAreParsed() {
        assertEquals(
                List.of(new BigDecimal("-1"), BigDecimal.ZERO, new BigDecimal("1")),
                SideLengthParser.parse(new String[]{"-1", "0", "1"}));
    }

    @Test
    void stripsSurroundingWhitespace() {
        assertEquals(
                List.of(new BigDecimal("3"), new BigDecimal("4"), new BigDecimal("5")),
                SideLengthParser.parse(new String[]{" 3", "4\t", "\n5 "}));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t"})
    void rejectsBlankArgument(String blankArgument) {
        assertTrue(errorMessageWhenParsing("3", blankArgument, "5").contains("must not be blank"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "3a", "1,5", "3 4", "NaN", "Infinity", "0x10", "1..2", "--1"})
    void rejectsMalformedNumber(String malformedNumber) {
        assertEquals("'" + malformedNumber + "' is not a valid number", errorMessageWhenParsing("3", "4", malformedNumber));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e1001", "1e-1001", "1e50000000"})
    void rejectsNumbersTooLargeOrTooPreciseForFastExactArithmetic(String extremeNumber) {
        assertTrue(errorMessageWhenParsing("1", "1", extremeNumber).contains("outside the supported range"));
    }

    @Test
    void acceptsNumbersAtTheEdgeOfSupportedRange() {
        assertDoesNotThrow(() -> SideLengthParser.parse(new String[]{"1e1000", "1e-1000", "1"}));
    }

    @Test
    void rejectsMissingArguments() {
        assertEquals("Expected exactly 3 side lengths, but got 0", errorMessageWhenParsing());
        assertEquals("Expected exactly 3 side lengths, but got 2", errorMessageWhenParsing("3", "4"));
    }

    @Test
    void rejectsTooManyArguments() {
        assertEquals("Expected exactly 3 side lengths, but got 4", errorMessageWhenParsing("3", "4", "5", "6"));
    }
}
