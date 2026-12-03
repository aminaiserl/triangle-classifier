package com.bms.triangle.cli;

final class InvalidArgumentsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    InvalidArgumentsException(String message) {
        super(message);
    }

    InvalidArgumentsException(String message, Throwable cause) {
        super(message, cause);
    }
}
