package com.kvk.backend.auth.controller.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Allowed roles a user can request during registration.
 * GUEST and ADMIN are not allowed externally.
 */
public enum RequestedRole {

    CUSTOMER,
    CONTRACTOR,
    SUPERVISOR;

    @JsonValue
    public String getValue() {
        return this.name();
    }

    @JsonCreator
    public static RequestedRole fromValue(String value) {
        if (value == null)
            return null;
        try {
            return RequestedRole.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid requestedRole '" + value + "'. Must be one of: CUSTOMER, CONTRACTOR, SUPERVISOR");
        }
    }
}
