package com.bubbletea.service;

import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only query service for listing orders, optionally filtered by status.
 * Orders are always returned in ascending id order with their cups attached.
 */
@Service
public class OrderQueryService {

    private static final Sort BY_ID_ASC = Sort.by(Sort.Direction.ASC, "id");

    private final OrderRepository orders;
    private final CupRepository cups;
    private final DrinkRepository drinks;

    public OrderQueryService(OrderRepository orders, CupRepository cups, DrinkRepository drinks) {
        this.orders = orders;
        this.cups = cups;
        this.drinks = drinks;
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
