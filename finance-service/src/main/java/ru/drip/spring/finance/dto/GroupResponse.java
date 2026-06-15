package ru.drip.spring.finance.dto;

import java.time.Instant;
import java.util.List;

public record GroupResponse(Long id, String name, Long ownerId, Instant createdAt, List<MemberResponse> members) {
}
