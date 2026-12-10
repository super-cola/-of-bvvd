package com.bubbletea.service;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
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
    private final CustomerRepository customers;

    public PaymentService(
            OrderRepository orders,
            CupRepository cups,
            DrinkRepository drinks,
            CustomerRepository customers) {
        this.orders = orders;
        this.cups = cups;
        this.drinks = drinks;
        this.customers = customers;
    }

    /**
     * Loads a NEW order, pays it using the static payment and promotion rules,
     * persists the updated order and returns its DTO with all cups.
     */
    @Transactional
    public OrderResponse pay(long id) {
        Order order = findOrder(id);
        List<Cup> orderCups = cups.findByOrderIdOrderByIdAsc(id);
        CustomerType customerType = customers.findById(order.getCustomerId())
                .map(Customer::getType)
                .orElse(CustomerType.REGULAR);
        pay(order, orderCups, customerType);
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

    /** Promotion choice and discount computed for an order. */
    public record PromotionResult(Promotion promotion, int discountFen) {
    }

    /**
     * Computes the best promotion from subtotal, cup prices and customer type.
     * Eligible discounts: STUDENT (10% off), DUO (cheapest cup / 2 when >= 2 cups),
     * BIG_ORDER (1500 fen off when subtotal >= 10000). Ties keep the first in
     * STUDENT -> DUO -> BIG_ORDER order; 0 discount yields Promotion.NONE.
     */
    public static PromotionResult choosePromotion(
            int subtotal, List<Integer> cupPrices, CustomerType customerType) {
        Promotion bestPromotion = Promotion.NONE;
        int bestDiscount = 0;

        if (customerType == CustomerType.STUDENT) {
            int studentDiscount = subtotal * 10 / 100;
            if (studentDiscount > bestDiscount) {
                bestDiscount = studentDiscount;
                bestPromotion = Promotion.STUDENT;
            }
        }

        if (cupPrices.size() >= 2) {
            int cheapest = cupPrices.stream().mapToInt(Integer::intValue).min().orElse(0);
            int duoDiscount = cheapest / 2;
            if (duoDiscount > bestDiscount) {
                bestDiscount = duoDiscount;
                bestPromotion = Promotion.DUO;
            }
        }

        if (subtotal >= 10_000) {
            int bigOrderDiscount = 1500;
            if (bigOrderDiscount > bestDiscount) {
                bestDiscount = bigOrderDiscount;
                bestPromotion = Promotion.BIG_ORDER;
            }
        }

        return new PromotionResult(bestPromotion, bestDiscount);
    }

    /**
     * Pays a NEW order assuming a REGULAR customer.
     */
    public static void pay(Order order, List<Cup> cups) {
        pay(order, cups, CustomerType.REGULAR);
    }

    /**
     * Pays a NEW order that has at least one cup: computes subtotal from cup
     * prices, applies the best promotion for the customer type, writes total and
     * marks the order PAID.
     */
    public static void pay(Order order, List<Cup> cups, CustomerType customerType) {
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
        List<Integer> cupPrices = cups.stream().map(Cup::getPriceFen).toList();
        PromotionResult promo = choosePromotion(subtotal, cupPrices, customerType);
        order.setSubtotalFen(subtotal);
        order.setDiscountFen(promo.discountFen());
        order.setTotalFen(subtotal - promo.discountFen());
        order.setPromotion(promo.promotion());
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
