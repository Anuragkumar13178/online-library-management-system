package com.librarymanagement.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void missingResourcesReturnNotFound() {
        assertEquals(HttpStatus.NOT_FOUND, handler.missing(new NoSuchElementException("Book not found.")).getStatusCode());
    }

    @Test
    void invalidBusinessRequestsReturnBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, handler.bad(new IllegalArgumentException("Invalid payment.")).getStatusCode());
    }

    @Test
    void authorizationFailuresReturnForbidden() {
        assertEquals(HttpStatus.FORBIDDEN, handler.forbidden().getStatusCode());
    }

    @Test
    void duplicateResourcesReturnConflict() {
        assertEquals(HttpStatus.CONFLICT, handler.conflict(new DuplicateResourceException("Email is already registered.")).getStatusCode());
    }

}

