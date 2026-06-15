package ru.drip.spring.finance.dto;

import jakarta.validation.constraints.NotNull;
import ru.drip.spring.finance.model.GroupRole;

public record AddMemberRequest(@NotNull Long userId, GroupRole role) {
}
