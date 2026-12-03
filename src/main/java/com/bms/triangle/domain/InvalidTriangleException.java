package com.bms.triangle.domain;

public final class InvalidTriangleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    InvalidTriangleException(String message) {
        super(message);
    }

    InvalidTriangleException(String message, Throwable cause) {
        super(message, cause);
    }
}
