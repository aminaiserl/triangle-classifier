package com.bms.triangle.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * An immutable, always-valid triangle defined by its three side lengths.
 *
 * <p>All invariants are enforced at construction time, so any {@code Triangle} instance that exists
 * is guaranteed to be geometrically valid:
 * <ul>
 *     <li>every side length is strictly positive;</li>
 *     <li>the sides satisfy the strict triangle inequality (the sum of any two sides is greater than
 *     the third). Degenerate triangles, whose vertices are collinear, are rejected.</li>
 * </ul>
 *
 * <p>Side lengths are compared by numeric value using {@link BigDecimal#compareTo}, never
 * {@link BigDecimal#equals}, so {@code 2.0} and {@code 2.00} are treated as the same length.
 */
public final class Triangle {

    /** The classification of a triangle by the number of equal sides. */
    public enum Type {
        /** All three sides are equal. */
        EQUILATERAL,
        /** Exactly two sides are equal. */
        ISOSCELES,
        /** No two sides are equal. */
        SCALENE
    }

    private final BigDecimal sideA;
    private final BigDecimal sideB;
    private final BigDecimal sideC;
    private final Type type;

    /**
     * Creates a triangle from three side lengths.
     *
     * @throws NullPointerException     if any side is {@code null}
     * @throws IllegalArgumentException if any side is not positive, or the sides violate the
     *                                  triangle inequality
     */
    public Triangle(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        this.sideA = requirePositive(sideA, "a");
        this.sideB = requirePositive(sideB, "b");
        this.sideC = requirePositive(sideC, "c");
        requireTriangleInequality(this.sideA, this.sideB, this.sideC);
        this.type = classify(this.sideA, this.sideB, this.sideC);
    }

    public Type getType() {
        return type;
    }

    /** Returns the side lengths in the order they were supplied. */
    public List<BigDecimal> getSides() {
        return List.of(sideA, sideB, sideC);
    }

    @Override
    public String toString() {
        return "Triangle[sides=" + sideA + ", " + sideB + ", " + sideC + ", type=" + type + "]";
    }

    private static BigDecimal requirePositive(BigDecimal side, String name) {
        Objects.requireNonNull(side, () -> "Side " + name + " must not be null");
        if (side.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Side " + name + " must be greater than zero, but was " + side.toPlainString());
        }
        return side;
    }

    /**
     * For positive sides it is sufficient to check that the two shortest sides together are longer
     * than the longest side; the other two inequalities then hold automatically.
     */
    private static void requireTriangleInequality(BigDecimal a, BigDecimal b, BigDecimal c) {
        BigDecimal longest = a.max(b).max(c);
        BigDecimal sumOfOtherTwo = a.add(b).add(c).subtract(longest);
        if (sumOfOtherTwo.compareTo(longest) <= 0) {
            throw new IllegalArgumentException(
                    "Sides " + a.toPlainString() + ", " + b.toPlainString() + ", " + c.toPlainString()
                            + " do not form a triangle: the sum of any two sides must be greater than the third");
        }
    }

    private static Type classify(BigDecimal a, BigDecimal b, BigDecimal c) {
        boolean abEqual = a.compareTo(b) == 0;
        boolean bcEqual = b.compareTo(c) == 0;
        boolean acEqual = a.compareTo(c) == 0;

        if (abEqual && bcEqual) {
            return Type.EQUILATERAL;
        }
        if (abEqual || bcEqual || acEqual) {
            return Type.ISOSCELES;
        }
        return Type.SCALENE;
    }
}
