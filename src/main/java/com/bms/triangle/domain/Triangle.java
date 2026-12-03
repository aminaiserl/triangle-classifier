package com.bms.triangle.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class Triangle {

    public enum Type {
        EQUILATERAL,
        ISOSCELES,
        SCALENE
    }

    private final BigDecimal sideA;
    private final BigDecimal sideB;
    private final BigDecimal sideC;
    private final Type type;

    public Triangle(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        this.sideA = requireGreaterThanZero(sideA, "a");
        this.sideB = requireGreaterThanZero(sideB, "b");
        this.sideC = requireGreaterThanZero(sideC, "c");
        requireLongestSideShorterThanSumOfOtherTwo(this.sideA, this.sideB, this.sideC);
        this.type = classifyBySideEquality(this.sideA, this.sideB, this.sideC);
    }

    public Type getType() {
        return type;
    }

    public List<BigDecimal> getSides() {
        return List.of(sideA, sideB, sideC);
    }

    @Override
    public String toString() {
        return "Triangle[sides=" + sideA + ", " + sideB + ", " + sideC + ", type=" + type + "]";
    }

    private static BigDecimal requireGreaterThanZero(BigDecimal side, String sideName) {
        Objects.requireNonNull(side, () -> "Side " + sideName + " must not be null");
        if (side.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Side " + sideName + " must be greater than zero, but was " + side.toPlainString());
        }
        return side;
    }

    private static void requireLongestSideShorterThanSumOfOtherTwo(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        BigDecimal longestSide = sideA.max(sideB).max(sideC);
        BigDecimal sumOfOtherTwoSides = sideA.add(sideB).add(sideC).subtract(longestSide);
        if (sumOfOtherTwoSides.compareTo(longestSide) <= 0) {
            throw new IllegalArgumentException(
                    "Sides " + sideA.toPlainString() + ", " + sideB.toPlainString() + ", " + sideC.toPlainString()
                            + " do not form a triangle: the sum of any two sides must be greater than the third");
        }
    }

    private static Type classifyBySideEquality(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        boolean aEqualsB = haveSameLength(sideA, sideB);
        boolean bEqualsC = haveSameLength(sideB, sideC);
        boolean aEqualsC = haveSameLength(sideA, sideC);

        if (aEqualsB && bEqualsC) {
            return Type.EQUILATERAL;
        }
        if (aEqualsB || bEqualsC || aEqualsC) {
            return Type.ISOSCELES;
        }
        return Type.SCALENE;
    }

    private static boolean haveSameLength(BigDecimal firstSide, BigDecimal secondSide) {
        return firstSide.compareTo(secondSide) == 0;
    }
}
