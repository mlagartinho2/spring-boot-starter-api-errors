package com.llizzard.apiproblems;

import org.springframework.http.HttpStatus;

public enum CommonErrorCode implements ErrorCode {
    VALIDATION("COM-001", "Validation failed", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED("COM-002", "Unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("COM-003", "Forbidden", HttpStatus.FORBIDDEN),
    NOT_FOUND("COM-004", "Resource not found", HttpStatus.NOT_FOUND),
    CONFLICT("COM-005", "Conflict", HttpStatus.CONFLICT),
    RATE_LIMIT("COM-006", "Too many requests", HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL("COM-999", "Unexpected error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code; private final String title; private final HttpStatus status;
    CommonErrorCode(String code, String title, HttpStatus status) {
        this.code = code; this.title = title; this.status = status;
    }
    public String code() { return code; }
    public String title() { return title; }
    public HttpStatus status() { return status; }
}