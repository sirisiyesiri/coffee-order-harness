package com.example.coffeeorder.repository;

import com.example.coffeeorder.entity.PointLedger;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointLedgerRepository extends JpaRepository<PointLedger, UUID> {
}
