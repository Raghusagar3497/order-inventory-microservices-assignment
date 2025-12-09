package com.assignment.order.controller;

// ... (imports) ...

import com.assignment.order.dto.OrderRequest;
import com.assignment.order.entity.Order;
import com.assignment.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/v1.0/order")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody OrderRequest request) {
        Order order = service.placeOrder(request);
        return ResponseEntity.ok(order);
    }

}