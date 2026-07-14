package com.example.coffeeorder.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "point_ledgers")
public class PointLedger {

    @Id
    private UUID id;
    private String userId;
    private long amount;
    @Enumerated(EnumType.STRING)
    private PointLedgerType type;
    private UUID orderId;
    private Instant createdAt;

    protected PointLedger() {
    }

    private PointLedger(String userId, long amount, PointLedgerType type, UUID orderId, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.orderId = orderId;
        this.createdAt = createdAt;
    }

    public static PointLedger charge(String userId, long amount, Instant createdAt) {
        return new PointLedger(userId, amount, PointLedgerType.CHARGE, null, createdAt);
    }

    public static PointLedger payment(String userId, long amount, UUID orderId, Instant createdAt) {
        return new PointLedger(userId, -amount, PointLedgerType.PAYMENT, orderId, createdAt);
    }

    public enum PointLedgerType { CHARGE, PAYMENT }
}
