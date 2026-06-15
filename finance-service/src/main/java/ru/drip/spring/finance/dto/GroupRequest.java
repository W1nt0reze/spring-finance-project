package ru.drip.spring.finance.dto;

import jakarta.validation.constraints.NotBlank;

public record GroupRequest(@NotBlank String name) {
}
