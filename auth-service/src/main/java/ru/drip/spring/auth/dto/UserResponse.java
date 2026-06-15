package ru.drip.spring.auth.dto;

import java.time.Instant;
import ru.drip.spring.auth.domain.UserRole;

public record UserResponse(Long id, String email, String firstName, String lastName, UserRole role, Instant createdAt) {
}
