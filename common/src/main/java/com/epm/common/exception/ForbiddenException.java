package com.epm.common.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends EpmException {
    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }
}
