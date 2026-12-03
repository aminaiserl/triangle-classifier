package com.bms.triangle.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputParserTest {

    private static String messageOf(String... args) {
        return assertThrows(IllegalArgumentException.class, () -> InputParser.parse(args)).getMessage();
    }

    @Test
    void parsesIntegersAndDecimalsExactly() {
        assertEquals(
                List.of(new BigDecimal("3"), new BigDecimal("4.50"), new BigDecimal("0.1")),
                InputParser.parse(new String[]{"3", "4.50", "0.1"}));
    }

    @Test
    void acceptsOtherFormsSupportedByBigDecimal() {
        List<BigDecimal> sides = InputParser.parse(new String[]{"1E2", ".5", "+7"});

        // compareTo, not equals: 1E+2 and 100 are the same value with different scales.
        assertEquals(0, sides.get(0).compareTo(new BigDecimal("100")));
        assertEquals(0, sides.get(1).compareTo(new BigDecimal("0.5")));
        assertEquals(0, sides.get(2).compareTo(new BigDecimal("7")));
    }

    @Test
    void doesNotApplyDomainRules_negativeAndZeroValuesAreParsed() {
        assertEquals(
                List.of(new BigDecimal("-1"), BigDecimal.ZERO, new BigDecimal("1")),
                InputParser.parse(new String[]{"-1", "0", "1"}));
    }

    @Test
    void stripsSurroundingWhitespace() {
        assertEquals(
                List.of(new BigDecimal("3"), new BigDecimal("4"), new BigDecimal("5")),
                InputParser.parse(new String[]{" 3", "4\t", "\n5 "}));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t"})
    void rejectsBlankArgument(String blank) {
        assertTrue(messageOf("3", blank, "5").contains("must not be blank"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "3a", "1,5", "3 4", "NaN", "Infinity", "0x10", "1..2", "--1"})
    void rejectsMalformedNumber(String malformed) {
        assertEquals("'" + malformed + "' is not a valid number", messageOf("3", "4", malformed));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e1001", "1e-1001", "1e50000000"})
    void rejectsNumbersOutsideSupportedRange(String huge) {
        assertTrue(messageOf("1", "1", huge).contains("outside the supported range"));
    }

    @Test
    void acceptsNumbersAtTheEdgeOfSupportedRange() {
        InputParser.parse(new String[]{"1e1000", "1e-1000", "1"}); // must not throw
    }

    @Test
    void rejectsMissingArguments() {
        assertEquals("Expected exactly 3 side lengths, but got 0", messageOf());
        assertEquals("Expected exactly 3 side lengths, but got 2", messageOf("3", "4"));
    }

    @Test
    void rejectsTooManyArguments() {
        assertEquals("Expected exactly 3 side lengths, but got 4", messageOf("3", "4", "5", "6"));
    }
}
