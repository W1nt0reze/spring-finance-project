package ru.drip.spring.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionItem(Long id, BigDecimal amount, String type, LocalDate date, String description,
                              Long categoryId, String categoryName, Long userId, Long groupId) {
}
