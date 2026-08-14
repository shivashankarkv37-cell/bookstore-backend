package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.dto.CheckoutRequest;
import com.booknest.booknest_backend.dto.OrderResponse;
import com.booknest.booknest_backend.security.CustomUserDetails;
import com.booknest.booknest_backend.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public OrderResponse checkout(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CheckoutRequest request) {

        return orderService.checkout(
                user.getUserId(),
                request
        );
    }

    @GetMapping
    public List<OrderResponse> getMyOrders(
            @AuthenticationPrincipal CustomUserDetails user) {

        return orderService.getMyOrders(
                user.getUserId()
        );
    }

    @GetMapping("/{orderId}")
    public OrderResponse getMyOrder(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long orderId) {

        return orderService.getMyOrder(
                user.getUserId(),
                orderId
        );
    }
}