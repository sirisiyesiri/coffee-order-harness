package com.example.coffeeorder.dto.point;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ChargePointRequest(@NotBlank String userId, @Positive long amount) {
}
