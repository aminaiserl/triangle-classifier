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

    private final SideLength sideA;
    private final SideLength sideB;
    private final SideLength sideC;
    private final Type type;

    public Triangle(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        this.sideA = toSideLength(sideA, "a");
        this.sideB = toSideLength(sideB, "b");
        this.sideC = toSideLength(sideC, "c");
        requireLongestSideShorterThanSumOfOtherTwo(this.sideA, this.sideB, this.sideC);
        this.type = classifyBySideEquality(this.sideA, this.sideB, this.sideC);
    }

    public Type getType() {
        return type;
    }

    public List<BigDecimal> getSides() {
        return List.of(sideA.getValue(), sideB.getValue(), sideC.getValue());
    }

    @Override
    public String toString() {
        return "Triangle[sides=" + sideA + ", " + sideB + ", " + sideC + ", type=" + type + "]";
    }

    private static SideLength toSideLength(BigDecimal value, String sideName) {
        Objects.requireNonNull(value, () -> "Side " + sideName + " must not be null");
        try {
            return new SideLength(value);
        } catch (InvalidSideLengthException invalidSideLength) {
            throw new InvalidTriangleException("Side " + sideName + " " + invalidSideLength.getProblem(), invalidSideLength);
        }
    }

    private static void requireLongestSideShorterThanSumOfOtherTwo(SideLength sideA, SideLength sideB, SideLength sideC) {
        BigDecimal lengthA = sideA.getValue();
        BigDecimal lengthB = sideB.getValue();
        BigDecimal lengthC = sideC.getValue();
        BigDecimal longestSide = lengthA.max(lengthB).max(lengthC);
        BigDecimal sumOfOtherTwoSides = lengthA.add(lengthB).add(lengthC).subtract(longestSide);
        if (sumOfOtherTwoSides.compareTo(longestSide) <= 0) {
            throw new InvalidTriangleException("Sides " + sideA + ", " + sideB + ", " + sideC
                    + " do not form a triangle: the sum of any two sides must be greater than the third");
        }
    }

    private static Type classifyBySideEquality(SideLength sideA, SideLength sideB, SideLength sideC) {
        boolean aEqualsB = sideA.equals(sideB);
        boolean bEqualsC = sideB.equals(sideC);
        boolean aEqualsC = sideA.equals(sideC);

        if (aEqualsB && bEqualsC) {
            return Type.EQUILATERAL;
        }
        if (aEqualsB || bEqualsC || aEqualsC) {
            return Type.ISOSCELES;
        }
        return Type.SCALENE;
    }
}
