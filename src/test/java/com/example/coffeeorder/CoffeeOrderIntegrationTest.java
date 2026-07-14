package com.example.coffeeorder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.coffeeorder.dto.order.OrderResponse;
import com.example.coffeeorder.dto.order.PopularMenuResponse;
import com.example.coffeeorder.dto.point.PointBalanceResponse;
import com.example.coffeeorder.entity.Menu;
import com.example.coffeeorder.exception.InsufficientBalanceException;
import com.example.coffeeorder.repository.CoffeeOrderRepository;
import com.example.coffeeorder.repository.MenuRepository;
import com.example.coffeeorder.repository.OutboxEventRepository;
import com.example.coffeeorder.repository.PointAccountRepository;
import com.example.coffeeorder.repository.PointLedgerRepository;
import com.example.coffeeorder.service.OrderService;
import com.example.coffeeorder.service.PointService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "coffee-order.outbox.fixed-delay-ms=600000")
class CoffeeOrderIntegrationTest {

    @Autowired
    private PointService pointService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private MenuRepository menuRepository;
    @Autowired
    private PointAccountRepository accountRepository;
    @Autowired
    private CoffeeOrderRepository orderRepository;
    @Autowired
    private PointLedgerRepository ledgerRepository;
    @Autowired
    private OutboxEventRepository outboxRepository;

    private Menu americano;

    @BeforeEach
    void setUp() {
        outboxRepository.deleteAll();
        ledgerRepository.deleteAll();
        orderRepository.deleteAll();
        accountRepository.deleteAll();
        americano = menuRepository.findAllByActiveTrueOrderByIdAsc().get(0);
    }

    @Test
    void chargesPointsAndPaysForOrderAtomically() {
        PointBalanceResponse charged = pointService.charge("user-1", 10_000);
        OrderResponse order = orderService.placeOrder("user-1", americano.getId());

        assertThat(charged.balance()).isEqualTo(10_000);
        assertThat(order.paymentAmount()).isEqualTo(americano.getPrice());
        assertThat(order.remainingBalance()).isEqualTo(10_000 - americano.getPrice());
        assertThat(orderRepository.count()).isEqualTo(1);
        assertThat(ledgerRepository.count()).isEqualTo(2);
        assertThat(outboxRepository.count()).isEqualTo(1);
    }

    @Test
    void rejectsOrderWithoutSufficientBalanceAndRollsBack() {
        pointService.charge("user-2", americano.getPrice() - 1);

        assertThatThrownBy(() -> orderService.placeOrder("user-2", americano.getId()))
            .isInstanceOf(InsufficientBalanceException.class);
        assertThat(orderRepository.count()).isZero();
        assertThat(outboxRepository.count()).isZero();
        assertThat(accountRepository.findById("user-2").orElseThrow().getBalance())
            .isEqualTo(americano.getPrice() - 1);
    }

    @Test
    void allowsOnlyOneOrderWhenConcurrentRequestsCompeteForOneMenuPrice() throws Exception {
        pointService.charge("concurrent-user", americano.getPrice());
        int workers = 8;
        ExecutorService executor = Executors.newFixedThreadPool(workers);
        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int index = 0; index < workers; index++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    try {
                        orderService.placeOrder("concurrent-user", americano.getId());
                        return true;
                    } catch (InsufficientBalanceException exception) {
                        return false;
                    }
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            long successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get(10, TimeUnit.SECONDS)) {
                    successes++;
                }
            }

            assertThat(successes).isEqualTo(1);
            assertThat(accountRepository.findById("concurrent-user").orElseThrow().getBalance()).isZero();
            assertThat(orderRepository.count()).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void returnsTopThreePopularMenus() {
        List<Menu> menus = menuRepository.findAllByActiveTrueOrderByIdAsc();
        int[] counts = {1, 4, 3, 2};
        for (int menuIndex = 0; menuIndex < menus.size(); menuIndex++) {
            Menu menu = menus.get(menuIndex);
            String userId = "popular-user-" + menuIndex;
            pointService.charge(userId, menu.getPrice() * counts[menuIndex]);
            for (int orderIndex = 0; orderIndex < counts[menuIndex]; orderIndex++) {
                orderService.placeOrder(userId, menu.getId());
            }
        }

        List<PopularMenuResponse> popularMenus = orderService.getPopularMenus();

        assertThat(popularMenus).hasSize(3);
        assertThat(popularMenus).extracting(PopularMenuResponse::orderCount)
            .containsExactly(4L, 3L, 2L);
    }
}
