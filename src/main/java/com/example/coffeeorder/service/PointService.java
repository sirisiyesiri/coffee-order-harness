package com.example.coffeeorder.service;

import com.example.coffeeorder.dto.point.PointBalanceResponse;
import com.example.coffeeorder.entity.PointLedger;
import com.example.coffeeorder.exception.ResourceNotFoundException;
import com.example.coffeeorder.repository.PointAccountRepository;
import com.example.coffeeorder.repository.PointLedgerRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PointService {

    private final PointAccountRepository accountRepository;
    private final PointLedgerRepository ledgerRepository;
    private final Clock clock;

    public PointService(PointAccountRepository accountRepository,
                        PointLedgerRepository ledgerRepository, Clock clock) {
        this.accountRepository = accountRepository;
        this.ledgerRepository = ledgerRepository;
        this.clock = clock;
    }

    @Transactional
    public PointBalanceResponse charge(String userId, long amount) {
        accountRepository.insertIfAbsent(userId);
        if (accountRepository.addBalance(userId, amount) != 1) {
            throw new ResourceNotFoundException("Point account was not found");
        }
        ledgerRepository.save(PointLedger.charge(userId, amount, Instant.now(clock)));
        long balance = accountRepository.findById(userId).orElseThrow().getBalance();
        return new PointBalanceResponse(userId, balance);
    }
}
