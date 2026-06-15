package ru.drip.spring.finance.dto;

import java.time.Instant;
import ru.drip.spring.finance.model.GroupRole;

public record MemberResponse(Long id, Long groupId, Long userId, GroupRole roleInGroup, Instant joinedAt) {
}
