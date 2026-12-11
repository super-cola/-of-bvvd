package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bubbletea.dto.AddCupRequest;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Drink;
import com.bubbletea.model.DrinkKind;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Size;
import com.bubbletea.model.Topping;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import com.bubbletea.repository.ToppingRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the order use cases. The repositories are Mockito mocks and
 * CupPriceService is the real one: no Spring context and no database.
 */
class OrderServiceTest {

    private OrderRepository orders;
    private CupRepository cups;
    private CustomerRepository customers;
    private DrinkRepository drinks;
    private ToppingRepository toppings;
    private OrderService service;

    @BeforeEach
    void setUp() {
        orders = mock(OrderRepository.class);
        cups = mock(CupRepository.class);
        customers = mock(CustomerRepository.class);
        drinks = mock(DrinkRepository.class);
        toppings = mock(ToppingRepository.class);
        service = new OrderService(orders, cups, customers, drinks, toppings,
                new CupPriceService());
    }

    @Test
    void creatingAnOrderForAnUnknownCustomerFails() {
        when(customers.existsById(999L)).thenReturn(false);

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.createOrder(999L));

        assertEquals(400, error.getStatus());
        assertEquals("UNKNOWN_CUSTOMER", error.getError());
        verify(orders, never()).save(any());
    }

    @Test
    void addingACupToAPaidOrderFails() {
        Order paid = new Order(1L);
        paid.setStatus(OrderStatus.PAID);
        when(orders.findById(1L)).thenReturn(Optional.of(paid));

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.addCup(1L, new AddCupRequest("D01", Size.M, Ice.NORMAL, List.of())));

        assertEquals(400, error.getStatus());
        assertEquals("INVALID_STATE", error.getError());
        verify(cups, never()).save(any());
    }

    @Test
    void addingACupWithAnUnknownDrinkFails() {
        when(orders.findById(1L)).thenReturn(Optional.of(new Order(1L)));
        when(drinks.findById("D99")).thenReturn(Optional.empty());

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.addCup(1L, new AddCupRequest("D99", Size.M, Ice.NORMAL, List.of())));

        assertEquals(400, error.getStatus());
        assertEquals("UNKNOWN_DRINK", error.getError());
        verify(cups, never()).save(any());
    }

    @Test
    void thePriceOfTheCupIsComputedOnTheServer() {
        when(orders.findById(1L)).thenReturn(Optional.of(new Order(1L)));
        Drink d01 = mock(Drink.class);
        when(d01.getId()).thenReturn("D01");
        when(d01.getName()).thenReturn("Classic Milk Tea");
        when(d01.getKind()).thenReturn(DrinkKind.DRINK);
        when(d01.getPriceMFen()).thenReturn(1400);
        when(drinks.findById("D01")).thenReturn(Optional.of(d01));
        Topping pearl = mock(Topping.class);
        when(pearl.getCode()).thenReturn("PEARL");
        when(pearl.getPriceFen()).thenReturn(200);
        when(toppings.findAllById(List.of("PEARL"))).thenReturn(List.of(pearl));
        when(cups.save(any(Cup.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CupResponse cup = service.addCup(1L,
                new AddCupRequest("D01", Size.L, Ice.LESS, List.of("PEARL")));

        assertEquals(1900, cup.priceFen()); // 1400 + 300 (size L) + 200
        assertEquals(List.of("PEARL"), cup.toppings());
        assertEquals("Classic Milk Tea", cup.drinkName());
    }

    @Test
    void readingAnUnknownOrderFails() {
        when(orders.findById(999L)).thenReturn(Optional.empty());

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.getOrder(999L));

        assertEquals(404, error.getStatus());
        assertEquals("UNKNOWN_ORDER", error.getError());
    }

    @Test
    void anOrderComesBackWithItsCupsAndTheirDrinkNames() {
        Order order = new Order(1L);
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(cups.findByOrderIdOrderByIdAsc(1L)).thenReturn(List.of(
                new Cup(1L, "D01", Size.L, Ice.LESS, "PEARL,PUDDING", 2200),
                new Cup(1L, "D05", Size.M, Ice.NORMAL, "", 2100)));
        Drink d01 = mock(Drink.class);
        when(d01.getId()).thenReturn("D01");
        when(d01.getName()).thenReturn("Classic Milk Tea");
        Drink d05 = mock(Drink.class);
        when(d05.getId()).thenReturn("D05");
        when(d05.getName()).thenReturn("Grapefruit Smoothie");
        when(drinks.findAllById(any())).thenReturn(List.of(d01, d05));

        OrderResponse response = service.getOrder(1L);

        assertEquals(OrderStatus.NEW, response.status());
        assertEquals(2, response.cups().size());
        assertEquals("Classic Milk Tea", response.cups().get(0).drinkName());
        assertEquals("Grapefruit Smoothie", response.cups().get(1).drinkName());
        assertEquals(2200, response.cups().get(0).priceFen());
    }

    @Test
    void anEmptyToppingTextBecomesAnEmptyList() {
        Order order = new Order(1L);
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(cups.findByOrderIdOrderByIdAsc(1L)).thenReturn(List.of(
                new Cup(1L, "D05", Size.M, Ice.NORMAL, "", 2100)));
        when(drinks.findAllById(any())).thenReturn(List.of());

        OrderResponse response = service.getOrder(1L);

        assertEquals(List.of(), response.cups().get(0).toppings());
    }
}
