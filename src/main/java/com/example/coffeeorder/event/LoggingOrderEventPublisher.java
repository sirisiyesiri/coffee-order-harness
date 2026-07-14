package com.example.coffeeorder.event;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingOrderEventPublisher.class);

    @Override
    public void publish(UUID eventId, String eventType, String payload) {
        log.info("Published order event. eventId={}, eventType={}, payload={}", eventId, eventType, payload);
    }
}
