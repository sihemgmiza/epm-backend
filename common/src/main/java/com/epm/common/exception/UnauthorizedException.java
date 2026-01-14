package com.epm.common.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends EpmException {
    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
}
