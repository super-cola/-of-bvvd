package com.bubbletea.dto;

import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * One order as sent to the frontend, with all its cups. Money is in fen.
 * Owned by member B and shared with A and C: the payment, cancellation and
 * order-list endpoints return the same shape.
 */
public record OrderResponse(
        Long id,
        Long customerId,
        OrderStatus status,
        List<CupResponse> cups,
        int subtotalFen,
        int discountFen,
        int totalFen,
        Promotion promotion,
        LocalDateTime createdAt) {

    /** Builds the response of an order from the entity and its cups. */
    public static OrderResponse of(Order order, List<CupResponse> cups) {
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getStatus(),
                cups, order.getSubtotalFen(), order.getDiscountFen(), order.getTotalFen(),
                order.getPromotion(), order.getCreatedAt());
    }
}
