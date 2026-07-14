package com.example.coffeeorder.controller;

import com.example.coffeeorder.dto.point.ChargePointRequest;
import com.example.coffeeorder.dto.point.PointBalanceResponse;
import com.example.coffeeorder.service.PointService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/points")
public class PointController {

    private final PointService pointService;

    public PointController(PointService pointService) {
        this.pointService = pointService;
    }

    @PostMapping("/charges")
    @ResponseStatus(HttpStatus.CREATED)
    public PointBalanceResponse charge(@Valid @RequestBody ChargePointRequest request) {
        return pointService.charge(request.userId(), request.amount());
    }
}
