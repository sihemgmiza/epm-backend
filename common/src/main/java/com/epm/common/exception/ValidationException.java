package com.epm.common.exception;

import org.springframework.http.HttpStatus;

public class ValidationException extends EpmException {
    public ValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "VALIDATION_ERROR");
    }

    public ValidationException(String message, String field) {
        super(message, HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", field);
    }
}
