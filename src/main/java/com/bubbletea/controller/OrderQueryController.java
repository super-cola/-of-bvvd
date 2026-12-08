package com.bubbletea.controller;

import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.service.OrderQueryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only list endpoint for orders, with optional status filtering.
 * Invalid status values fail enum conversion and return 400 INVALID_DATA
 * through ApiErrorHandler.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {

    private final OrderQueryService orderQueryService;

    public OrderQueryController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping
    public List<OrderResponse> list(@RequestParam(required = false) OrderStatus status) {
        return status == null
                ? orderQueryService.findAll()
                : orderQueryService.findByStatus(status);
    }
}
