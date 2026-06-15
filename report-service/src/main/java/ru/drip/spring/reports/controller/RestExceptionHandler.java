package ru.drip.spring.reports.controller;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import ru.drip.spring.reports.dto.ApiError;
import ru.drip.spring.reports.dto.FieldErrorItem;

@RestControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError validation(MethodArgumentNotValidException ex) {
        List<FieldErrorItem> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorItem(error.getField(), error.getDefaultMessage()))
                .toList();
        return new ApiError(Instant.now(), 400, "VALIDATION_ERROR", "Проверьте данные в форме", details);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError badRequest(IllegalArgumentException ex) {
        return new ApiError(Instant.now(), 400, "BAD_REQUEST", ex.getMessage(), List.of());
    }

    @ExceptionHandler(HttpStatusCodeException.class)
    ResponseEntity<ApiError> financeServiceError(HttpStatusCodeException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        return ResponseEntity.status(status)
                .body(new ApiError(Instant.now(), status.value(), "FINANCE_SERVICE_ERROR",
                        financeMessage(status), List.of()));
    }

    @ExceptionHandler(ResourceAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    ApiError financeServiceUnavailable(ResourceAccessException ex) {
        return new ApiError(Instant.now(), 503, "SERVICE_UNAVAILABLE",
                "Сервис финансов сейчас недоступен. Проверьте, что finance-service запущен", List.of());
    }

    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    ApiError financeServiceUnknownError(RestClientException ex) {
        return new ApiError(Instant.now(), 502, "FINANCE_SERVICE_ERROR",
                "Сервис финансов вернул ошибку при сборке отчета", List.of());
    }

    private String financeMessage(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> "Проверьте параметры отчета";
            case UNAUTHORIZED -> "Сначала войдите в систему";
            case FORBIDDEN -> "Нет доступа к выбранной группе или пользователю";
            case NOT_FOUND -> "Выбранные данные не найдены";
            default -> "Сервис финансов вернул ошибку при сборке отчета";
        };
    }
}
