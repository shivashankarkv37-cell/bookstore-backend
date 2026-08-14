package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.dto.OrderResponse;
import com.booknest.booknest_backend.service.OrderService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(
            OrderService orderService) {

        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {

        return orderService.getAllOrders();
    }

    @PutMapping("/{orderId}/status")
    public OrderResponse updateStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {

        return orderService.updateStatus(
                orderId,
                status.toUpperCase()
        );
    }
}