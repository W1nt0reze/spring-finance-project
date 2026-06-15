package ru.drip.spring.finance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import ru.drip.spring.finance.model.TransactionType;

public record TransactionRequest(
        @NotNull @Positive BigDecimal amount,
        @NotNull TransactionType type,
        @NotNull LocalDate date,
        String description,
        @NotNull Long categoryId,
        Long groupId
) {
}
