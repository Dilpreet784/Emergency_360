package com.emergency360.exception;

/** Thrown when the client sends invalid or logically incorrect data. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
