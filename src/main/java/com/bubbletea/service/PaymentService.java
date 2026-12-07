package com.bubbletea.service;

import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import java.util.List;

/**
 * Payment and cancellation rules for orders.
 *
 * The two methods are static and only touch the objects they are given: no
 * Spring, no database. That keeps the rules unit-testable without any context
 * (see PaymentServiceTest). The service methods that load an order, call these
 * rules and return a DTO are added with the controllers.
 */
public final class PaymentService {

    private PaymentService() {
    }

    /**
     * Pays a NEW order that has at least one cup: the subtotal is the sum of the
     * cup prices, there is no discount, the total equals the subtotal and the
     * status becomes PAID.
     */
    public static void pay(Order order, List<Cup> cups) {
        if (order.getStatus() != OrderStatus.NEW) {
            throw new BusinessException(400, "INVALID_STATE",
                    "Order " + order.getId() + " is not NEW, cannot pay");
        }
        if (cups.isEmpty()) {
            throw new BusinessException(400, "INVALID_STATE",
                    "Order " + order.getId() + " has no cup, cannot pay");
        }
        int subtotal = 0;
        for (Cup cup : cups) {
            subtotal += cup.getPriceFen();
        }
        order.setSubtotalFen(subtotal);
        order.setDiscountFen(0);
        order.setTotalFen(subtotal);
        order.setPromotion(Promotion.NONE);
        order.setStatus(OrderStatus.PAID);
    }

    /**
     * Cancels a NEW order: the status becomes CANCELLED and the money columns
     * stay at 0 (a cancelled order is never paid).
     */
    public static void cancel(Order order) {
        if (order.getStatus() != OrderStatus.NEW) {
            throw new BusinessException(400, "INVALID_STATE",
                    "Order " + order.getId() + " is not NEW, cannot cancel");
        }
        order.setStatus(OrderStatus.CANCELLED);
    }
}
