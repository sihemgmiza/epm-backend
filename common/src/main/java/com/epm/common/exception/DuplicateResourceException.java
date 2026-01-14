package com.epm.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends EpmException {
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(
            String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue),
            HttpStatus.CONFLICT,
            "DUPLICATE_RESOURCE",
            fieldName
        );
    }
}
