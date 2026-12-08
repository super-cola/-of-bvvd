package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.model.Size;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.DrinkRepository;
import com.bubbletea.repository.OrderRepository;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the payment and cancellation rules. Plain JUnit: no Spring
 * context and no database, the rules only need plain objects.
 */
class PaymentServiceTest {

    private Order newOrder() {
        return new Order(1L);
    }

    private Cup cup(int priceFen) {
        return new Cup(null, "D01", Size.M, Ice.NORMAL, "", priceFen);
    }

    @Test
    void payingAnOrderWithoutCupIsRejected() {
        Order order = newOrder();

        BusinessException error = assertThrows(BusinessException.class,
                () -> PaymentService.pay(order, Collections.emptyList()));

        assertEquals(400, error.getStatus());
        assertEquals("INVALID_STATE", error.getError());
        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void payingTwiceIsRejected() {
        Order order = newOrder();
        PaymentService.pay(order, List.of(cup(1400)));

        BusinessException error = assertThrows(BusinessException.class,
                () -> PaymentService.pay(order, List.of(cup(1400))));

        assertEquals(400, error.getStatus());
        assertEquals("INVALID_STATE", error.getError());
    }

    @Test
    void payingTwoCupsSumsTheCupPrices() {
        Order order = newOrder();

        PaymentService.pay(order, List.of(cup(1400), cup(1600)));

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3000, order.getSubtotalFen());
        assertEquals(0, order.getDiscountFen());
        assertEquals(3000, order.getTotalFen());
        assertEquals(Promotion.NONE, order.getPromotion());
    }

    @Test
    void cancellingAPaidOrderIsRejected() {
        Order order = newOrder();
        PaymentService.pay(order, List.of(cup(1400)));

        BusinessException error = assertThrows(BusinessException.class,
                () -> PaymentService.cancel(order));

        assertEquals(400, error.getStatus());
        assertEquals("INVALID_STATE", error.getError());
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void cancellingANewOrderKeepsTheMoneyColumnsAtZero() {
        Order order = newOrder();

        PaymentService.cancel(order);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(0, order.getSubtotalFen());
        assertEquals(0, order.getDiscountFen());
        assertEquals(0, order.getTotalFen());
    }

    @Test
    void operatingOnACancelledOrderIsRejected() {
        Order order = newOrder();
        PaymentService.cancel(order);

        BusinessException payError = assertThrows(BusinessException.class,
                () -> PaymentService.pay(order, List.of(cup(1400))));
        BusinessException cancelError = assertThrows(BusinessException.class,
                () -> PaymentService.cancel(order));

        assertEquals("INVALID_STATE", payError.getError());
        assertEquals("INVALID_STATE", cancelError.getError());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void payingAnUnknownOrderThrows404() {
        OrderRepository orders = mock(OrderRepository.class);
        CupRepository cups = mock(CupRepository.class);
        DrinkRepository drinks = mock(DrinkRepository.class);
        when(orders.findById(99L)).thenReturn(Optional.empty());
        PaymentService service = new PaymentService(orders, cups, drinks);

        BusinessException error = assertThrows(BusinessException.class, () -> service.pay(99L));

        assertEquals(404, error.getStatus());
        assertEquals("UNKNOWN_ORDER", error.getError());
        verifyNoInteractions(cups, drinks);
    }

    @Test
    void cancellingAnUnknownOrderThrows404() {
        OrderRepository orders = mock(OrderRepository.class);
        CupRepository cups = mock(CupRepository.class);
        DrinkRepository drinks = mock(DrinkRepository.class);
        when(orders.findById(99L)).thenReturn(Optional.empty());
        PaymentService service = new PaymentService(orders, cups, drinks);

        BusinessException error = assertThrows(BusinessException.class, () -> service.cancel(99L));

        assertEquals(404, error.getStatus());
        assertEquals("UNKNOWN_ORDER", error.getError());
        verifyNoInteractions(cups, drinks);
    }
}
