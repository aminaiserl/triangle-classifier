package com.bms.triangle.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriangleTest {

    private static Triangle triangle(String a, String b, String c) {
        return new Triangle(new BigDecimal(a), new BigDecimal(b), new BigDecimal(c));
    }

    @Nested
    class Classification {

        @ParameterizedTest
        @CsvSource({"1, 1, 1", "2.5, 2.5, 2.5", "1000000000000, 1000000000000, 1000000000000"})
        void equilateral_whenAllSidesEqual(String a, String b, String c) {
            assertEquals(Triangle.Type.EQUILATERAL, triangle(a, b, c).getType());
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({
                "3, 3, 2", // unequal side last
                "3, 2, 3", // unequal side in the middle
                "2, 3, 3", // unequal side first
                "2, 2, 3", // unequal side longer than the equal pair
        })
        void isosceles_whenExactlyTwoSidesEqual_inAnyPosition(String a, String b, String c) {
            assertEquals(Triangle.Type.ISOSCELES, triangle(a, b, c).getType());
        }

        @ParameterizedTest
        @CsvSource({"3, 4, 5", "5, 3, 4", "4.1, 4.2, 4.3", "0.000001, 0.0000015, 0.000002"})
        void scalene_whenNoSidesEqual(String a, String b, String c) {
            assertEquals(Triangle.Type.SCALENE, triangle(a, b, c).getType());
        }
    }

    @Nested
    class DecimalSemantics {

        @Test
        void sidesWithDifferentScaleButSameValue_areEqual() {
            assertEquals(Triangle.Type.EQUILATERAL, triangle("2", "2.0", "2.00").getType());
            assertEquals(Triangle.Type.ISOSCELES, triangle("2.0", "3", "2.00").getType());
        }

        @Test
        void sidesThatDifferOnlyInDistantDecimalPlace_areNotEqual() {
            assertEquals(Triangle.Type.ISOSCELES, triangle("1", "1", "1.0000000000000000000001").getType());
            assertEquals(Triangle.Type.SCALENE, triangle("3", "3.0000000000000000000001", "3.0000000000000000000002").getType());
        }

        @Test
        void triangleInequality_isEvaluatedExactly_notWithBinaryFloatingPoint() {
            // With doubles 0.1 + 0.2 == 0.30000000000000004 > 0.3, wrongly accepting a degenerate triangle.
            assertThrows(IllegalArgumentException.class, () -> triangle("0.1", "0.2", "0.3"));
        }

        @Test
        void sidesAreKeptExactlyAsSupplied() {
            assertEquals(
                    List.of(new BigDecimal("2.0"), new BigDecimal("3"), new BigDecimal("4.00")),
                    triangle("2.0", "3", "4.00").getSides());
        }
    }

    @Nested
    class SideLengthValidation {

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({
                "0, 1, 1", "1, 0, 1", "1, 1, 0",
                "0.0, 1, 1", "0, 0, 0",
                "-1, 1, 1", "1, -1, 1", "1, 1, -1",
                "-0.0001, 1, 1", "-3, -4, -5",
        })
        void rejectsZeroOrNegativeSide(String a, String b, String c) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> triangle(a, b, c));
            assertTrue(e.getMessage().contains("must be greater than zero"), e.getMessage());
        }

        @Test
        void rejectsNullSide() {
            assertThrows(NullPointerException.class, () -> new Triangle(null, BigDecimal.ONE, BigDecimal.ONE));
            assertThrows(NullPointerException.class, () -> new Triangle(BigDecimal.ONE, null, BigDecimal.ONE));
            assertThrows(NullPointerException.class, () -> new Triangle(BigDecimal.ONE, BigDecimal.ONE, null));
        }
    }

    @Nested
    class TriangleInequality {

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 10", "10, 1, 2", "2, 10, 1"})
        void rejectsSidesWhereOneIsLongerThanTheOtherTwoCombined(String a, String b, String c) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> triangle(a, b, c));
            assertTrue(e.getMessage().contains("do not form a triangle"), e.getMessage());
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 3", "3, 1, 2", "2, 3, 1", "1, 1, 2", "1.5, 1.5, 3.00"})
        void rejectsDegenerateTriangle_whereTwoSidesSumExactlyToTheThird(String a, String b, String c) {
            assertThrows(IllegalArgumentException.class, () -> triangle(a, b, c));
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 2.9999999999999999999999", "2.9999999999999999999999, 1, 2", "1, 1, 1.9999999999999999999999"})
        void acceptsTriangleJustInsideTheBoundary(String a, String b, String c) {
            triangle(a, b, c); // must not throw
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 3.0000000000000000000001", "3.0000000000000000000001, 1, 2"})
        void rejectsTriangleJustOutsideTheBoundary(String a, String b, String c) {
            assertThrows(IllegalArgumentException.class, () -> triangle(a, b, c));
        }
    }
}
