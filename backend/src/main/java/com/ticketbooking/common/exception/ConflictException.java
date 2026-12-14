package com.ticketbooking.common.exception;

/** Thrown when a request clashes with the current state (e.g. seat already taken). Mapped to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
