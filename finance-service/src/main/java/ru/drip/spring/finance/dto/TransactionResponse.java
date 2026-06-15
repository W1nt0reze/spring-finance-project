package ru.drip.spring.finance.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import ru.drip.spring.finance.model.TransactionType;

public record TransactionResponse(Long id, BigDecimal amount, TransactionType type, LocalDate date, String description,
                                  Long categoryId, String categoryName, Long userId, Long groupId,
                                  Instant createdAt, Instant updatedAt) {
}
