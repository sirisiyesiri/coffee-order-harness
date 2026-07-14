package com.example.coffeeorder.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(@NotBlank String userId, @Positive long menuId) {
}
