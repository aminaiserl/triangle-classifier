package com.bms.triangle.application;

import com.bms.triangle.domain.Triangle;

import java.math.BigDecimal;

/**
 * Use case: classify a triangle given its three side lengths.
 *
 * <p>This is intentionally thin. All rules live in {@link Triangle}; this class is the single
 * entry point the delivery layer (the CLI) calls, so the CLI never has to know how the domain
 * model is constructed.
 */
public final class ClassifyTriangle {

    private ClassifyTriangle() {
    }

    /**
     * @throws IllegalArgumentException if the sides do not form a valid triangle
     */
    public static Triangle.Type classify(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        return new Triangle(sideA, sideB, sideC).getType();
    }
}
