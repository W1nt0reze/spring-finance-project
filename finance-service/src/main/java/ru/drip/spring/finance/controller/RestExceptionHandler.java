package ru.drip.spring.finance.controller;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.drip.spring.finance.dto.ApiError;
import ru.drip.spring.finance.dto.FieldErrorItem;
import ru.drip.spring.finance.exception.BusinessRuleException;
import ru.drip.spring.finance.exception.NotFoundException;

@RestControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError validation(MethodArgumentNotValidException ex) {
        List<FieldErrorItem> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorItem(error.getField(), error.getDefaultMessage()))
                .toList();
        return new ApiError(Instant.now(), 400, "VALIDATION_ERROR", "Invalid input data", details);
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    ApiError notFound(NotFoundException ex) {
        return new ApiError(Instant.now(), 404, "NOT_FOUND", ex.getMessage(), List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    ApiError forbidden(AccessDeniedException ex) {
        return new ApiError(Instant.now(), 403, "ACCESS_DENIED", ex.getMessage(), List.of());
    }

    @ExceptionHandler(BusinessRuleException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError businessRule(BusinessRuleException ex) {
        return new ApiError(Instant.now(), 400, "BUSINESS_RULE_VIOLATION", ex.getMessage(), List.of());
    }
}
