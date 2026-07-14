package com.example.coffeeorder.event;

import java.util.UUID;

public interface OrderEventPublisher {
    void publish(UUID eventId, String eventType, String payload);
}
