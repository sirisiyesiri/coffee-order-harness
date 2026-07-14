package com.example.coffeeorder.dto.order;

import java.time.Instant;
import java.util.UUID;

public record OrderResponse(UUID orderId, String userId, long menuId, String menuName,
                            long paymentAmount, long remainingBalance, Instant orderedAt) {
}
