package com.campusloop.inventory.api;

import java.util.Map;

/** The error body shared by both services (specs/api.md, Error format). {@code details} is always present. */
public record ApiError(String error, String message, Map<String, Object> details) {

    public static ApiError of(String error, String message) {
        return new ApiError(error, message, Map.of());
    }
}
