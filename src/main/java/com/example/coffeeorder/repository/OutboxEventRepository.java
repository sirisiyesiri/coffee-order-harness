package com.example.coffeeorder.repository;

import com.example.coffeeorder.entity.OutboxEvent;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select e from OutboxEvent e
         where e.status = com.example.coffeeorder.entity.OutboxEvent.OutboxStatus.PENDING
           and e.nextAttemptAt <= :now
         order by e.createdAt asc
        """)
    List<OutboxEvent> findPublishable(@Param("now") Instant now, Pageable pageable);
}
