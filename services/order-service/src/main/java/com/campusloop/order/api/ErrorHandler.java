package com.campusloop.order.api;

import com.campusloop.order.domain.InsufficientStockException;
import com.campusloop.order.domain.InvalidOrderException;
import com.campusloop.order.inventory.InventoryUnavailableException;
import com.campusloop.order.inventory.ItemNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.Map;
import java.util.TreeMap;

/** Every error this service returns uses the ApiError body (specs/api.md). */
@RestControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    @ExceptionHandler(InvalidOrderException.class)
    public ResponseEntity<ApiError> invalid(InvalidOrderException e) {
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_FAILED",
                "Some fields are missing or invalid.", new TreeMap<>(e.fieldErrors())));
    }

    /** Malformed JSON, or a value of the wrong type (reported against its field). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e) {
        if (e.getMostSpecificCause() instanceof MismatchedInputException mismatch && !mismatch.getPath().isEmpty()) {
            Class<?> target = mismatch.getTargetType();
            boolean wholeNumber = target == Integer.class || target == int.class
                    || target == Long.class || target == long.class;
            String message = wholeNumber ? "Must be a whole number." : "Has the wrong type.";
            return ResponseEntity.badRequest().body(new ApiError("VALIDATION_FAILED",
                    "Some fields are missing or invalid.", Map.of(fieldPath(mismatch), message)));
        }
        return ResponseEntity.badRequest().body(ApiError.of("VALIDATION_FAILED",
                "The request body is not valid JSON for an order."));
    }

    /** Same path style as the validation errors, e.g. {@code items[0].quantity}. */
    private static String fieldPath(JacksonException e) {
        StringBuilder path = new StringBuilder();
        for (JacksonException.Reference ref : e.getPath()) {
            if (ref.getPropertyName() != null) {
                path.append(path.isEmpty() ? "" : ".").append(ref.getPropertyName());
            } else if (ref.getIndex() >= 0) {
                path.append('[').append(ref.getIndex()).append(']');
            }
        }
        return path.toString();
    }

    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ItemNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiError.of("ITEM_NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiError> shortage(InsufficientStockException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("INSUFFICIENT_STOCK",
                "Some items do not have enough stock.", Map.of("shortages", e.shortages())));
    }

    @ExceptionHandler(InventoryUnavailableException.class)
    public ResponseEntity<ApiError> inventoryDown(InventoryUnavailableException e) {
        log.error("Inventory service call failed", e);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiError.of("INVENTORY_UNAVAILABLE",
                "Inventory is temporarily unavailable. Please try again."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e) {
        // Spring's request errors (unknown path, wrong method, ...) keep their status and headers.
        if (e instanceof ErrorResponse response) {
            HttpStatusCode status = response.getStatusCode();
            HttpStatus known = HttpStatus.resolve(status.value());
            String code = known != null ? known.name() : "REQUEST_ERROR";
            String message = known != null ? known.getReasonPhrase() + "." : "The request could not be processed.";
            return ResponseEntity.status(status).headers(response.getHeaders()).body(ApiError.of(code, message));
        }
        // Anything unexpected: log it, but never expose internals to the client.
        log.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.of("INTERNAL_ERROR", "Something went wrong. Please try again."));
    }
}
