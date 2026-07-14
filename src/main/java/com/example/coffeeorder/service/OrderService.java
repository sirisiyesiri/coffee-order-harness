package com.example.coffeeorder.service;

import com.example.coffeeorder.dto.order.OrderResponse;
import com.example.coffeeorder.dto.order.PopularMenuResponse;
import com.example.coffeeorder.entity.CoffeeOrder;
import com.example.coffeeorder.entity.Menu;
import com.example.coffeeorder.entity.OutboxEvent;
import com.example.coffeeorder.entity.PointLedger;
import com.example.coffeeorder.exception.InsufficientBalanceException;
import com.example.coffeeorder.exception.ResourceNotFoundException;
import com.example.coffeeorder.repository.CoffeeOrderRepository;
import com.example.coffeeorder.repository.MenuRepository;
import com.example.coffeeorder.repository.OutboxEventRepository;
import com.example.coffeeorder.repository.PointAccountRepository;
import com.example.coffeeorder.repository.PointLedgerRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final MenuRepository menuRepository;
    private final PointAccountRepository accountRepository;
    private final PointLedgerRepository ledgerRepository;
    private final CoffeeOrderRepository orderRepository;
    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public OrderService(MenuRepository menuRepository, PointAccountRepository accountRepository,
                        PointLedgerRepository ledgerRepository, CoffeeOrderRepository orderRepository,
                        OutboxEventRepository outboxRepository, ObjectMapper objectMapper, Clock clock) {
        this.menuRepository = menuRepository;
        this.accountRepository = accountRepository;
        this.ledgerRepository = ledgerRepository;
        this.orderRepository = orderRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Transactional
    public OrderResponse placeOrder(String userId, long menuId) {
        Menu menu = menuRepository.findById(menuId)
            .filter(Menu::isActive)
            .orElseThrow(() -> new ResourceNotFoundException("Menu was not found"));

        if (accountRepository.deductIfSufficient(userId, menu.getPrice()) != 1) {
            if (!accountRepository.existsById(userId)) {
                throw new ResourceNotFoundException("Point account was not found");
            }
            throw new InsufficientBalanceException("Point balance is insufficient");
        }

        Instant now = Instant.now(clock);
        UUID orderId = UUID.randomUUID();
        CoffeeOrder order = orderRepository.save(new CoffeeOrder(orderId, userId, menu, now));
        ledgerRepository.save(PointLedger.payment(userId, menu.getPrice(), orderId, now));
        outboxRepository.save(new OutboxEvent(
            UUID.randomUUID(), orderId, "ORDER_PAID", serializeEvent(order), now));

        long remainingBalance = accountRepository.findById(userId).orElseThrow().getBalance();
        return new OrderResponse(orderId, userId, menuId, menu.getName(), menu.getPrice(), remainingBalance, now);
    }

    @Transactional(readOnly = true)
    public List<PopularMenuResponse> getPopularMenus() {
        Instant from = Instant.now(clock).minus(7, ChronoUnit.DAYS);
        return orderRepository.findPopularMenus(from, PageRequest.of(0, 3)).stream()
            .map(view -> new PopularMenuResponse(view.getMenuId(), view.getName(), view.getOrderCount()))
            .toList();
    }

    private String serializeEvent(CoffeeOrder order) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                "userId", order.getUserId(),
                "menuId", order.getMenuId(),
                "paymentAmount", order.getPaymentAmount()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Order event serialization failed", exception);
        }
    }

}
