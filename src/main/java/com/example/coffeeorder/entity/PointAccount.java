package com.example.coffeeorder.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "point_accounts")
public class PointAccount {

    @Id
    private String userId;
    private long balance;

    protected PointAccount() {
    }

    public PointAccount(String userId) {
        this.userId = userId;
    }

    public String getUserId() { return userId; }
    public long getBalance() { return balance; }
}
