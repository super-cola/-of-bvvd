package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Drink;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Size;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

/**
 * Unit tests for OrderQueryService with Mockito stubs: no Spring context
 * and no database.
 */
class OrderQueryServiceTest {

    private static final Sort BY_ID_ASC = Sort.by(Sort.Direction.ASC, "id");

    private final OrderRepository orders = mock(OrderRepository.class);
    private final CupRepository cups = mock(CupRepository.class);
    private final DrinkRepository drinks = mock(DrinkRepository.class);
    private final CustomerRepository customers = mock(CustomerRepository.class);
    private final OrderQueryService service = new OrderQueryService(orders, cups, drinks, customers);

    private Order orderWithIdAndStatus(long id, OrderStatus status) {
        return orderWithDetails(id, 1L, status, LocalDateTime.of(2026, 12, 10, 12, 0));
    }

    private Order orderWithDetails(long id, long customerId, OrderStatus status, LocalDateTime createdAt) {
        Order order = mock(Order.class);
        when(order.getId()).thenReturn(id);
        when(order.getCustomerId()).thenReturn(customerId);
        when(order.getStatus()).thenReturn(status);
        when(order.getCreatedAt()).thenReturn(createdAt);
        return order;
    }

    @Test
    void findAllReturnsOrdersWithCupsAndDrinkNamesSortedById() {
        Order first = orderWithIdAndStatus(1L, OrderStatus.PAID);
        Order second = orderWithIdAndStatus(2L, OrderStatus.NEW);
        Cup cup = new Cup(1L, "D01", Size.L, Ice.LESS, "PEARL,PUDDING", 2200);
        Drink drink = mock(Drink.class);
        when(drink.getId()).thenReturn("D01");
        when(drink.getName()).thenReturn("Classic Milk Tea");

        when(orders.findAll(BY_ID_ASC)).thenReturn(List.of(first, second));
        when(cups.findByOrderIdOrderByIdAsc(1L)).thenReturn(List.of(cup));
        when(cups.findByOrderIdOrderByIdAsc(2L)).thenReturn(List.of());
        when(drinks.findAllById(List.of("D01"))).thenReturn(List.of(drink));

        List<OrderResponse> responses = service.findAll();

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(1, responses.get(0).cups().size());
        assertEquals("Classic Milk Tea", responses.get(0).cups().get(0).drinkName());
        assertEquals(List.of("PEARL", "PUDDING"), responses.get(0).cups().get(0).toppings());
        assertEquals(2L, responses.get(1).id());
        assertTrue(responses.get(1).cups().isEmpty());
    }

    @Test
    void findByStatusFiltersMatchingOrdersOnly() {
        Order paid = orderWithIdAndStatus(1L, OrderStatus.PAID);
        Order cancelled = orderWithIdAndStatus(2L, OrderStatus.CANCELLED);

        when(orders.findAll(BY_ID_ASC)).thenReturn(List.of(paid, cancelled));
        when(cups.findByOrderIdOrderByIdAsc(1L)).thenReturn(List.of());

        List<OrderResponse> responses = service.findByStatus(OrderStatus.PAID);

        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(OrderStatus.PAID, responses.get(0).status());
        verifyNoInteractions(drinks);
    }

    @Test
    void findByCustomerIdReturnsCustomerOrdersNewestFirst() {
        Order older = orderWithDetails(2L, 1L, OrderStatus.PAID, LocalDateTime.of(2026, 12, 7, 10, 0));
        Order newer = orderWithDetails(5L, 1L, OrderStatus.PAID, LocalDateTime.of(2026, 12, 10, 10, 0));
        Order sameDayLaterId = orderWithDetails(7L, 1L, OrderStatus.NEW, LocalDateTime.of(2026, 12, 10, 10, 0));
        Order otherCustomer = orderWithDetails(6L, 2L, OrderStatus.PAID, LocalDateTime.of(2026, 12, 11, 10, 0));

        when(customers.existsById(1L)).thenReturn(true);
        when(orders.findAll(BY_ID_ASC)).thenReturn(List.of(older, newer, otherCustomer, sameDayLaterId));
        when(cups.findByOrderIdOrderByIdAsc(2L)).thenReturn(List.of());
        when(cups.findByOrderIdOrderByIdAsc(5L)).thenReturn(List.of());
        when(cups.findByOrderIdOrderByIdAsc(7L)).thenReturn(List.of());

        List<OrderResponse> responses = service.findByCustomerId(1L);

        assertEquals(List.of(7L, 5L, 2L), responses.stream().map(OrderResponse::id).toList());
        verifyNoInteractions(drinks);
    }

    @Test
    void findByCustomerIdThrowsUnknownCustomerWhenMissing() {
        when(customers.existsById(999L)).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.findByCustomerId(999L));

        assertEquals(404, ex.getStatus());
        assertEquals("UNKNOWN_CUSTOMER", ex.getError());
        verifyNoInteractions(orders, cups, drinks);
    }
}
