package com.example.coffeeorder.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coffee_orders")
public class CoffeeOrder {

    @Id
    private UUID id;
    private String userId;
    private Long menuId;
    private String menuName;
    private long paymentAmount;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private Instant orderedAt;

    protected CoffeeOrder() {
    }

    public CoffeeOrder(UUID id, String userId, Menu menu, Instant orderedAt) {
        this.id = id;
        this.userId = userId;
        this.menuId = menu.getId();
        this.menuName = menu.getName();
        this.paymentAmount = menu.getPrice();
        this.status = OrderStatus.PAID;
        this.orderedAt = orderedAt;
    }

    public UUID getId() { return id; }
    public String getUserId() { return userId; }
    public Long getMenuId() { return menuId; }
    public String getMenuName() { return menuName; }
    public long getPaymentAmount() { return paymentAmount; }
    public OrderStatus getStatus() { return status; }
    public Instant getOrderedAt() { return orderedAt; }

    public enum OrderStatus { PAID }
}
