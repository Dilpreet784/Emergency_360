package com.emergency360.enums;

/**
 * Roles available in the system.
 * USER      → can report incidents & trigger panic button
 * RESPONDER → can view & update incident status
 * ADMIN     → full access including dashboard & daily summary
 */
public enum Role {
    USER,
    RESPONDER,
    ADMIN
}
