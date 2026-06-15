package ru.drip.spring.finance.dto;

import java.time.LocalDate;
import ru.drip.spring.finance.model.TransactionType;

public record TransactionFilter(LocalDate fromDate, LocalDate toDate, Long categoryId, Long groupId, TransactionType type) {
}
