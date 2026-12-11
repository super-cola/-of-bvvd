package com.bubbletea.controller;

import com.bubbletea.dto.OrderResponse;
import com.bubbletea.service.OrderQueryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bonus endpoint returning a customer's order history, newest orders first.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerOrderHistoryController {

    private final OrderQueryService orderQueryService;

    public CustomerOrderHistoryController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping("/{id}/orders")
    public List<OrderResponse> history(@PathVariable long id) {
        return orderQueryService.findByCustomerId(id);
    }
}
