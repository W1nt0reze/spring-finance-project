package ru.drip.spring.finance.dto;

import java.time.Instant;
import java.util.List;

public record ApiError(Instant timestamp, int status, String error, String message, List<FieldErrorItem> details) {
}
