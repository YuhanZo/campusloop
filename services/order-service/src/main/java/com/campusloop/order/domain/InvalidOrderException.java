package com.campusloop.order.domain;

import java.util.Collections;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/** One or more validation failures, keyed by field path (e.g. {@code shipping.zip}). */
public class InvalidOrderException extends RuntimeException {

    private final SortedMap<String, String> fieldErrors;

    public InvalidOrderException(Map<String, String> fieldErrors) {
        super("Invalid order: " + fieldErrors.keySet());
        this.fieldErrors = Collections.unmodifiableSortedMap(new TreeMap<>(fieldErrors)); // sorted by field path
    }

    public SortedMap<String, String> fieldErrors() {
        return fieldErrors;
    }
}
