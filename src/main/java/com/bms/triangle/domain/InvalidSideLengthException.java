package com.bms.triangle.domain;

final class InvalidSideLengthException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String problem;

    InvalidSideLengthException(String problem) {
        super("Side length " + problem);
        this.problem = problem;
    }

    String getProblem() {
        return problem;
    }
}
