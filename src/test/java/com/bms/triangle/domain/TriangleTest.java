package com.bms.triangle.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriangleTest {

    private static Triangle triangleWithSides(String sideA, String sideB, String sideC) {
        return new Triangle(new BigDecimal(sideA), new BigDecimal(sideB), new BigDecimal(sideC));
    }

    @Nested
    class Classification {

        @ParameterizedTest
        @CsvSource({"1, 1, 1", "2.5, 2.5, 2.5", "1000000000000, 1000000000000, 1000000000000"})
        void equilateral_whenAllSidesEqual(String sideA, String sideB, String sideC) {
            assertEquals(Triangle.Type.EQUILATERAL, triangleWithSides(sideA, sideB, sideC).getType());
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}: unequal side {3}")
        @CsvSource({
                "3, 3, 2, last",
                "3, 2, 3, in the middle",
                "2, 3, 3, first",
                "2, 2, 3, longer than the equal pair",
        })
        void isosceles_whenExactlyTwoSidesEqual(String sideA, String sideB, String sideC, String unequalSidePosition) {
            assertEquals(Triangle.Type.ISOSCELES, triangleWithSides(sideA, sideB, sideC).getType());
        }

        @ParameterizedTest
        @CsvSource({"3, 4, 5", "5, 3, 4", "4.1, 4.2, 4.3", "0.000001, 0.0000015, 0.000002"})
        void scalene_whenNoSidesEqual(String sideA, String sideB, String sideC) {
            assertEquals(Triangle.Type.SCALENE, triangleWithSides(sideA, sideB, sideC).getType());
        }
    }

    @Nested
    class DecimalSemantics {

        @Test
        void sidesWithDifferentScaleButSameValue_areEqual() {
            assertEquals(Triangle.Type.EQUILATERAL, triangleWithSides("2", "2.0", "2.00").getType());
            assertEquals(Triangle.Type.ISOSCELES, triangleWithSides("2.0", "3", "2.00").getType());
        }

        @Test
        void sidesThatDifferOnlyInDistantDecimalPlace_areNotEqual() {
            assertEquals(Triangle.Type.ISOSCELES, triangleWithSides("1", "1", "1.0000000000000000000001").getType());
            assertEquals(Triangle.Type.SCALENE, triangleWithSides("3", "3.0000000000000000000001", "3.0000000000000000000002").getType());
        }

        @Test
        void rejectsDegenerateTriangleThatBinaryFloatingPointWouldAccept() {
            assertThrows(InvalidTriangleException.class, () -> triangleWithSides("0.1", "0.2", "0.3"));
        }

        @Test
        void keepsSidesExactlyAsSupplied() {
            assertEquals(
                    List.of(new BigDecimal("2.0"), new BigDecimal("3"), new BigDecimal("4.00")),
                    triangleWithSides("2.0", "3", "4.00").getSides());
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
        void rejectsZeroOrNegativeSide(String sideA, String sideB, String sideC) {
            InvalidTriangleException exception =
                    assertThrows(InvalidTriangleException.class, () -> triangleWithSides(sideA, sideB, sideC));
            assertTrue(exception.getMessage().contains("must be greater than zero"), exception.getMessage());
        }

        @Test
        void namesTheInvalidSide_andKeepsSideLengthErrorAsCause() {
            InvalidTriangleException exception =
                    assertThrows(InvalidTriangleException.class, () -> triangleWithSides("3", "-4", "5"));

            assertEquals("Side b must be greater than zero, but was -4", exception.getMessage());
            assertInstanceOf(InvalidSideLengthException.class, exception.getCause());
        }

        @Test
        void rejectsSideOutsideSupportedRange() {
            InvalidTriangleException exception =
                    assertThrows(InvalidTriangleException.class, () -> triangleWithSides("1", "1", "1e50000000"));

            assertTrue(exception.getMessage().startsWith("Side c is outside the supported range"), exception.getMessage());
            assertInstanceOf(InvalidSideLengthException.class, exception.getCause());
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
        void rejectsSidesWhereOneIsLongerThanTheOtherTwoCombined(String sideA, String sideB, String sideC) {
            InvalidTriangleException exception =
                    assertThrows(InvalidTriangleException.class, () -> triangleWithSides(sideA, sideB, sideC));
            assertTrue(exception.getMessage().contains("do not form a triangle"), exception.getMessage());
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 3", "3, 1, 2", "2, 3, 1", "1, 1, 2", "1.5, 1.5, 3.00"})
        void rejectsDegenerateTriangle_whereTwoSidesSumExactlyToTheThird(String sideA, String sideB, String sideC) {
            assertThrows(InvalidTriangleException.class, () -> triangleWithSides(sideA, sideB, sideC));
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 2.9999999999999999999999", "2.9999999999999999999999, 1, 2", "1, 1, 1.9999999999999999999999"})
        void acceptsTriangleJustInsideTheBoundary(String sideA, String sideB, String sideC) {
            assertDoesNotThrow(() -> triangleWithSides(sideA, sideB, sideC));
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @CsvSource({"1, 2, 3.0000000000000000000001", "3.0000000000000000000001, 1, 2"})
        void rejectsTriangleJustOutsideTheBoundary(String sideA, String sideB, String sideC) {
            assertThrows(InvalidTriangleException.class, () -> triangleWithSides(sideA, sideB, sideC));
        }
    }
}
