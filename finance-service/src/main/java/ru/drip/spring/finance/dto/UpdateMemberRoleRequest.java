package ru.drip.spring.finance.dto;

import jakarta.validation.constraints.NotNull;
import ru.drip.spring.finance.model.GroupRole;

public record UpdateMemberRoleRequest(@NotNull GroupRole role) {
}
