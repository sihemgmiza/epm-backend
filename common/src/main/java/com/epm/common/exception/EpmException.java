package com.epm.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class EpmException extends RuntimeException {
    private final HttpStatus status;
    private final String code;
    private final String field;

    public EpmException(String message) {
        super(message);
        this.status = HttpStatus.INTERNAL_SERVER_ERROR;
        this.code = "INTERNAL_ERROR";
        this.field = null;
    }

    public EpmException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.code = status.name();
        this.field = null;
    }

    public EpmException(String message, HttpStatus status, String code) {
        super(message);
        this.status = status;
        this.code = code;
        this.field = null;
    }

    public EpmException(String message, HttpStatus status, String code, String field) {
        super(message);
        this.status = status;
        this.code = code;
        this.field = field;
    }

    // Static factory methods
    public static EpmException badRequest(String message) {
        return new EpmException(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }

    public static EpmException notFound(String entityName, Object id) {
        return new EpmException(entityName + " not found with id: " + id, HttpStatus.NOT_FOUND, "NOT_FOUND");
    }

    public static EpmException notFound(String message) {
        return new EpmException(message, HttpStatus.NOT_FOUND, "NOT_FOUND");
    }

    public static EpmException conflict(String message) {
        return new EpmException(message, HttpStatus.CONFLICT, "CONFLICT");
    }

    public static EpmException forbidden(String message) {
        return new EpmException(message, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }

    public static EpmException unauthorized(String message) {
        return new EpmException(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }

    public static EpmException internalError(String message) {
        return new EpmException(message, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR");
    }

    public static EpmException businessRule(String ruleCode, String message) {
        return new EpmException(message, HttpStatus.UNPROCESSABLE_ENTITY, ruleCode);
    }
}
