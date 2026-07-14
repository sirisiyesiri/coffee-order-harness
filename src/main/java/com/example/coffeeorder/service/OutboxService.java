package com.example.coffeeorder.service;

import com.example.coffeeorder.entity.OutboxEvent;
import com.example.coffeeorder.event.OrderEventPublisher;
import com.example.coffeeorder.repository.OutboxEventRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxService {

    private final OutboxEventRepository outboxRepository;
    private final OrderEventPublisher eventPublisher;
    private final Clock clock;
    private final int batchSize;

    public OutboxService(OutboxEventRepository outboxRepository, OrderEventPublisher eventPublisher,
                         Clock clock, @Value("${coffee-order.outbox.batch-size:50}") int batchSize) {
        this.outboxRepository = outboxRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${coffee-order.outbox.fixed-delay-ms:1000}")
    @Transactional
    public void publishPendingEvents() {
        Instant now = Instant.now(clock);
        List<OutboxEvent> events = outboxRepository.findPublishable(now, PageRequest.of(0, batchSize));
        for (OutboxEvent event : events) {
            try {
                eventPublisher.publish(event.getId(), event.getEventType(), event.getPayload());
                event.markPublished(now);
            } catch (RuntimeException exception) {
                event.markFailed(now);
            }
        }
    }
}
