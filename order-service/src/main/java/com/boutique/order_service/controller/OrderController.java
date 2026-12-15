package com.boutique.order_service.controller;

import com.boutique.order_service.dto.CreateOrderRequest;
import com.boutique.order_service.dto.OrderResponse;
import com.boutique.order_service.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) { this.orderService = orderService; }

    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("status", "ok"); }

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse creer(@RequestAttribute("userId") Long userId,
                               @Valid @RequestBody CreateOrderRequest request) {
        return orderService.creer(userId, request);
    }

    @GetMapping("/api/orders")
    public List<OrderResponse> lister(@RequestAttribute("userId") Long userId) {
        return orderService.lister(userId);
    }

    @GetMapping("/api/orders/{id}")
    public OrderResponse obtenir(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        return orderService.obtenir(userId, id);
    }
}
