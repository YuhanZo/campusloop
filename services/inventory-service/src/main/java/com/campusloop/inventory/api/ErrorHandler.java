package com.campusloop.inventory.api;

import com.campusloop.inventory.domain.ItemNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Every error this service returns uses the ApiError body. */
@RestControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ItemNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiError.of("ITEM_NOT_FOUND", e.getMessage()));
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
