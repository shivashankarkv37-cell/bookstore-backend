package com.booknest.booknest_backend.controller;

import com.booknest.booknest_backend.entity.OrderItems;
import com.booknest.booknest_backend.service.OrderItemsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order-items")
public class OrderItemsController {

    private final OrderItemsService orderItemsService;

    public OrderItemsController(OrderItemsService orderItemsService) {
        this.orderItemsService = orderItemsService;
    }

    @GetMapping("/order/{orderId}")
    public List<OrderItems> getOrderItemsByOrderId(
            @PathVariable Long orderId) {

        return orderItemsService.getOrderItemsByOrderId(orderId);
    }
}