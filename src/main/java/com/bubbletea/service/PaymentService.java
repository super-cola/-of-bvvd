package com.bubbletea.service;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Payment and cancellation rules and service operations for orders.
 *
 * The two static methods only touch the objects they are given: no Spring, no
 * database, so the core rules remain unit-testable without any context
 * (see PaymentServiceTest). The instance methods load the order and cups,
 * apply the rules, persist the change and return the shared OrderResponse DTO.
 */
@Service
public class PaymentService {

    private final OrderRepository orders;
    private final CupRepository cups;
    private final DrinkRepository drinks;

    public PaymentService(OrderRepository orders, CupRepository cups, DrinkRepository drinks) {
        this.orders = orders;
        this.cups = cups;
        this.drinks = drinks;
    }

    /**
     * Loads a NEW order, pays it using the static payment rules, persists the
     * updated order and returns its DTO with all cups.
     */
    @Transactional
    public OrderResponse pay(long id) {
        Order order = findOrder(id);
        List<Cup> orderCups = cups.findByOrderIdOrderByIdAsc(id);
        pay(order, orderCups);
        Order saved = orders.save(order);
        return toOrderResponse(saved, orderCups);
    }

    /**
     * Loads a NEW order, cancels it using the static cancellation rules,
     * persists the updated order and returns its DTO with all cups.
     */
    @Transactional
    public OrderResponse cancel(long id) {
        Order order = findOrder(id);
        cancel(order);
        Order saved = orders.save(order);
        List<Cup> orderCups = cups.findByOrderIdOrderByIdAsc(id);
        return toOrderResponse(saved, orderCups);
    }

    private Order findOrder(long id) {
        return orders.findById(id)
                .orElseThrow(() -> new BusinessException(404, "UNKNOWN_ORDER",
                        "Order " + id + " does not exist"));
    }

    private OrderResponse toOrderResponse(Order order, List<Cup> orderCups) {
        if (orderCups.isEmpty()) {
            return OrderResponse.of(order, List.of());
        }
        List<String> drinkIds = orderCups.stream().map(Cup::getDrinkId).distinct().toList();
        Map<String, String> drinkNames = drinks.findAllById(drinkIds).stream()
                .collect(Collectors.toMap(Drink::getId, Drink::getName));
        List<CupResponse> cupResponses = orderCups.stream()
                .map(cup -> CupResponse.of(cup, drinkNames.getOrDefault(cup.getDrinkId(), "")))
                .toList();
        return OrderResponse.of(order, cupResponses);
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
