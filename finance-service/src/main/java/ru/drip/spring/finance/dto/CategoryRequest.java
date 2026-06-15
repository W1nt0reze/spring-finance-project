package ru.drip.spring.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.drip.spring.finance.model.TransactionType;

public record CategoryRequest(@NotBlank String name, @NotNull TransactionType type, Long groupId) {
}
