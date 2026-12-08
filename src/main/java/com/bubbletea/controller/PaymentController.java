package com.bubbletea.controller;

import com.bubbletea.dto.OrderResponse;
import com.bubbletea.service.PaymentService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Payment endpoint for orders. Errors are converted to the shared JSON shape
 * by ApiErrorHandler.
 */
@RestController
@RequestMapping("/api/orders")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable long id) {
        return paymentService.pay(id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable long id) {
        return paymentService.cancel(id);
    }
}
