package org.example.scoutingsys.analytics.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ClubLookupExceptionHandler {

    @ExceptionHandler(ClubNotFoundException.class)
    public ResponseEntity<LookupError> handleNotFound(ClubNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new LookupError(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
    }

    @ExceptionHandler(ClubServiceUnavailableException.class)
    public ResponseEntity<LookupError> handleUnavailable(ClubServiceUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new LookupError(HttpStatus.SERVICE_UNAVAILABLE.value(), ex.getMessage()));
    }

    public record LookupError(int status, String message) {
    }
}
