package com.bubbletea.service;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only query service for listing orders, optionally filtered by status or customer.
 */
@Service
public class OrderQueryService {

    private static final Sort BY_ID_ASC = Sort.by(Sort.Direction.ASC, "id");
    private static final Comparator<Order> NEWEST_FIRST = Comparator
            .comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Order::getId, Comparator.reverseOrder());

    private final OrderRepository orders;
    private final CupRepository cups;
    private final DrinkRepository drinks;
    private final CustomerRepository customers;

    public OrderQueryService(
            OrderRepository orders,
            CupRepository cups,
            DrinkRepository drinks,
            CustomerRepository customers) {
        this.orders = orders;
        this.cups = cups;
        this.drinks = drinks;
        this.customers = customers;
    }

    /** Lists all orders sorted by id ascending, each with its cups. */
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return toResponses(orders.findAll(BY_ID_ASC));
    }

    /** Lists orders with the given status, sorted by id ascending. */
    @Transactional(readOnly = true)
    public List<OrderResponse> findByStatus(OrderStatus status) {
        List<Order> matching = orders.findAll(BY_ID_ASC).stream()
                .filter(order -> order.getStatus() == status)
                .toList();
        return toResponses(matching);
    }

    /** Lists a customer's orders with newest orders first (404 if customer does not exist). */
    @Transactional(readOnly = true)
    public List<OrderResponse> findByCustomerId(long customerId) {
        if (!customers.existsById(customerId)) {
            throw new BusinessException(404, "UNKNOWN_CUSTOMER", "Customer " + customerId + " does not exist");
        }
        List<Order> matching = orders.findAll(BY_ID_ASC).stream()
                .filter(order -> Objects.equals(order.getCustomerId(), customerId))
                .sorted(NEWEST_FIRST)
                .toList();
        return toResponses(matching);
    }

    private List<OrderResponse> toResponses(List<Order> orderList) {
        if (orderList.isEmpty()) {
            return List.of();
        }
        Map<Long, List<Cup>> cupsByOrder = new LinkedHashMap<>();
        for (Order order : orderList) {
            cupsByOrder.put(order.getId(), cups.findByOrderIdOrderByIdAsc(order.getId()));
        }
        Map<String, String> drinkNames = loadDrinkNames(cupsByOrder);
        return orderList.stream()
                .map(order -> toOrderResponse(order, cupsByOrder.get(order.getId()), drinkNames))
                .toList();
    }

    private Map<String, String> loadDrinkNames(Map<Long, List<Cup>> cupsByOrder) {
        List<String> drinkIds = cupsByOrder.values().stream()
                .flatMap(List::stream)
                .map(Cup::getDrinkId)
                .distinct()
                .toList();
        if (drinkIds.isEmpty()) {
            return Map.of();
        }
        return drinks.findAllById(drinkIds).stream()
                .collect(Collectors.toMap(Drink::getId, Drink::getName));
    }

    private OrderResponse toOrderResponse(
            Order order, List<Cup> orderCups, Map<String, String> drinkNames) {
        List<CupResponse> cupResponses = orderCups.stream()
                .map(cup -> CupResponse.of(cup, drinkNames.getOrDefault(cup.getDrinkId(), "")))
                .toList();
        return OrderResponse.of(order, cupResponses);
    }
}
