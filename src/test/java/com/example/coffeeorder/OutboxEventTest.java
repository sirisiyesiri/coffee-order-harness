package com.example.coffeeorder;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.coffeeorder.entity.OutboxEvent;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OutboxEventTest {

    @Test
    void schedulesRetryWithBackoffAfterPublishingFailure() {
        Instant createdAt = Instant.parse("2026-07-14T00:00:00Z");
        Instant failedAt = createdAt.plusSeconds(1);
        OutboxEvent event = new OutboxEvent(
            UUID.randomUUID(), UUID.randomUUID(), "ORDER_PAID", "{}", createdAt);

        event.markFailed(failedAt);

        assertThat(event.getStatus()).isEqualTo(OutboxEvent.OutboxStatus.PENDING);
        assertThat(event.getAttempts()).isEqualTo(1);
        assertThat(event.getNextAttemptAt()).isEqualTo(failedAt.plusSeconds(2));
    }

    @Test
    void marksPublishedEventAsCompleted() {
        Instant now = Instant.parse("2026-07-14T00:00:00Z");
        OutboxEvent event = new OutboxEvent(UUID.randomUUID(), UUID.randomUUID(), "ORDER_PAID", "{}", now);

        event.markPublished(now);

        assertThat(event.getStatus()).isEqualTo(OutboxEvent.OutboxStatus.PUBLISHED);
        assertThat(event.getProcessedAt()).isEqualTo(now);
    }
}
