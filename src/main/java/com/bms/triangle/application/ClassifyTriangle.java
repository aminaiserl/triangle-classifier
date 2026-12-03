package com.bms.triangle.application;

import com.bms.triangle.domain.Triangle;

import java.math.BigDecimal;

public final class ClassifyTriangle {

    private ClassifyTriangle() {
    }

    public static Triangle.Type classify(BigDecimal sideA, BigDecimal sideB, BigDecimal sideC) {
        return new Triangle(sideA, sideB, sideC).getType();
    }
}
