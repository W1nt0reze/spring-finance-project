package ru.drip.spring.auth.dto;

public record AuthResponse(String token, UserResponse user) {
}
