package com.emergency360.exception;

/** Thrown when a user attempts an action they are not permitted to perform. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
