package com.bubbletea.controller;

import com.bubbletea.dto.AddCupRequest;
import com.bubbletea.dto.CreateOrderRequest;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The three order URLs of level 2: create an order, add a cup and read an
 * order. All errors go through the global error handler, so the JSON is
 * always { status, error, message }.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse order = orderService.createOrder(request.customerId());
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PostMapping("/{id}/cups")
    public ResponseEntity<CupResponse> addCup(
            @PathVariable Long id, @Valid @RequestBody AddCupRequest request) {
        CupResponse cup = orderService.addCup(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cup);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        return orderService.getOrder(id);
    }
}
