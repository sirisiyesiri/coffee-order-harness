package com.example.coffeeorder.controller;

import com.example.coffeeorder.dto.order.CreateOrderRequest;
import com.example.coffeeorder.dto.order.OrderResponse;
import com.example.coffeeorder.dto.order.PopularMenuResponse;
import com.example.coffeeorder.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.placeOrder(request.userId(), request.menuId());
    }

    @GetMapping("/popular-menus")
    public List<PopularMenuResponse> getPopularMenus() {
        return orderService.getPopularMenus();
    }
}
