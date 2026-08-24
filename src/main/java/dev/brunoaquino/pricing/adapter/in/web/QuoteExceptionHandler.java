package dev.brunoaquino.pricing.adapter.in.web;

import dev.brunoaquino.pricing.domain.DomainException;
import dev.brunoaquino.pricing.domain.QuoteNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class QuoteExceptionHandler {

    @ExceptionHandler(QuoteNotFoundException.class)
    ResponseEntity<ApiError> notFound(QuoteNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ApiError> badRequest(DomainException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> invalidBody(MethodArgumentNotValidException ex) {
        return error(HttpStatus.BAD_REQUEST, "Request body failed validation.");
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message
        ));
    }
}
