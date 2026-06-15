package ru.drip.spring.finance.dto;

import ru.drip.spring.finance.model.TransactionType;

public record CategoryResponse(Long id, String name, TransactionType type, Long ownerId, Long groupId, boolean isDefault) {
}
