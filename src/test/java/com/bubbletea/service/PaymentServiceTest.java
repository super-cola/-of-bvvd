package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Customer;
import com.bubbletea.model.CustomerType;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.model.Size;
import com.bubbletea.repository.CupRepository;
import com.bubbletea.repository.CustomerRepository;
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
    void payingOneCupForRegularCustomerAppliesNoPromotion() {
        Order order = newOrder();

        PaymentService.pay(order, List.of(cup(1400)), CustomerType.REGULAR);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(1400, order.getSubtotalFen());
        assertEquals(0, order.getDiscountFen());
        assertEquals(1400, order.getTotalFen());
        assertEquals(Promotion.NONE, order.getPromotion());
    }

    @Test
    void payingTwoCupsForRegularCustomerAppliesDuoDiscount() {
        Order order = newOrder();

        PaymentService.pay(order, List.of(cup(1400), cup(1600)), CustomerType.REGULAR);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3000, order.getSubtotalFen());
        assertEquals(700, order.getDiscountFen());
        assertEquals(2300, order.getTotalFen());
        assertEquals(Promotion.DUO, order.getPromotion());
    }

    @Test
    void studentCustomerGetsTenPercentDiscount() {
        Order order = newOrder();

        PaymentService.pay(order, List.of(cup(2200)), CustomerType.STUDENT);

        assertEquals(2200, order.getSubtotalFen());
        assertEquals(220, order.getDiscountFen());
        assertEquals(1980, order.getTotalFen());
        assertEquals(Promotion.STUDENT, order.getPromotion());
    }

    @Test
    void duoTakesHalfOfCheapestCup() {
        PaymentService.PromotionResult result = PaymentService.choosePromotion(
                5400, List.of(2200, 1400, 1800), CustomerType.REGULAR);

        assertEquals(Promotion.DUO, result.promotion());
        assertEquals(700, result.discountFen());
    }

    @Test
    void bigOrderAppliesAt10000AndNotAt9999() {
        PaymentService.PromotionResult below = PaymentService.choosePromotion(
                9999, List.of(9999), CustomerType.REGULAR);
        PaymentService.PromotionResult threshold = PaymentService.choosePromotion(
                10_000, List.of(10_000), CustomerType.REGULAR);

        assertEquals(Promotion.NONE, below.promotion());
        assertEquals(0, below.discountFen());
        assertEquals(Promotion.BIG_ORDER, threshold.promotion());
        assertEquals(1500, threshold.discountFen());
    }

    @Test
    void highestDiscountWinsWhenMultipleApply() {
        PaymentService.PromotionResult bigOrderWins = PaymentService.choosePromotion(
                10_000, List.of(10_000), CustomerType.STUDENT);
        PaymentService.PromotionResult duoWins = PaymentService.choosePromotion(
                10_000, List.of(4000, 6000), CustomerType.STUDENT);

        assertEquals(Promotion.BIG_ORDER, bigOrderWins.promotion());
        assertEquals(1500, bigOrderWins.discountFen());
        assertEquals(Promotion.DUO, duoWins.promotion());
        assertEquals(2000, duoWins.discountFen());
    }

    @Test
    void tiesPreferStudentThenDuoThenBigOrder() {
        PaymentService.PromotionResult studentOverDuo = PaymentService.choosePromotion(
                5000, List.of(1000, 4000), CustomerType.STUDENT);
        PaymentService.PromotionResult studentOverBigOrder = PaymentService.choosePromotion(
                15_000, List.of(15_000), CustomerType.STUDENT);
        PaymentService.PromotionResult duoOverBigOrder = PaymentService.choosePromotion(
                10_000, List.of(3000, 7000), CustomerType.REGULAR);

        assertEquals(Promotion.STUDENT, studentOverDuo.promotion());
        assertEquals(500, studentOverDuo.discountFen());
        assertEquals(Promotion.STUDENT, studentOverBigOrder.promotion());
        assertEquals(1500, studentOverBigOrder.discountFen());
        assertEquals(Promotion.DUO, duoOverBigOrder.promotion());
        assertEquals(1500, duoOverBigOrder.discountFen());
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
        CustomerRepository customers = mock(CustomerRepository.class);
        when(orders.findById(99L)).thenReturn(Optional.empty());
        PaymentService service = new PaymentService(orders, cups, drinks, customers);

        BusinessException error = assertThrows(BusinessException.class, () -> service.pay(99L));

        assertEquals(404, error.getStatus());
        assertEquals("UNKNOWN_ORDER", error.getError());
        verifyNoInteractions(cups, drinks, customers);
    }

    @Test
    void cancellingAnUnknownOrderThrows404() {
        OrderRepository orders = mock(OrderRepository.class);
        CupRepository cups = mock(CupRepository.class);
        DrinkRepository drinks = mock(DrinkRepository.class);
        CustomerRepository customers = mock(CustomerRepository.class);
        when(orders.findById(99L)).thenReturn(Optional.empty());
        PaymentService service = new PaymentService(orders, cups, drinks, customers);

        BusinessException error = assertThrows(BusinessException.class, () -> service.cancel(99L));

        assertEquals(404, error.getStatus());
        assertEquals("UNKNOWN_ORDER", error.getError());
        verifyNoInteractions(cups, drinks, customers);
    }

    @Test
    void payServiceLoadsCustomerTypeForStudentDiscount() {
        OrderRepository orders = mock(OrderRepository.class);
        CupRepository cups = mock(CupRepository.class);
        DrinkRepository drinks = mock(DrinkRepository.class);
        CustomerRepository customers = mock(CustomerRepository.class);

        Order order = newOrder();
        Cup c = cup(2200);
        when(orders.findById(1L)).thenReturn(Optional.of(order));
        when(cups.findByOrderIdOrderByIdAsc(1L)).thenReturn(List.of(c));
        when(customers.findById(1L)).thenReturn(Optional.of(new Customer("Li Wei", CustomerType.STUDENT)));
        when(orders.save(order)).thenReturn(order);
        when(drinks.findAllById(List.of("D01"))).thenReturn(List.of());

        PaymentService service = new PaymentService(orders, cups, drinks, customers);
        var response = service.pay(1L);

        assertEquals(2200, response.subtotalFen());
        assertEquals(220, response.discountFen());
        assertEquals(1980, response.totalFen());
        assertEquals(Promotion.STUDENT, response.promotion());
    }
}
