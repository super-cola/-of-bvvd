package com.bubbletea.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bubbletea.dto.ReportResponse;
import com.bubbletea.model.Cup;
import com.bubbletea.model.Ice;
import com.bubbletea.model.Order;
import com.bubbletea.model.Size;
import com.bubbletea.repository.OrderRepository;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ReportService without a Spring context or database.
 */
class ReportServiceTest {

    @Test
    void countsOnlyPaidOrdersAndSumsTotalFen() {
        Order paid1 = new Order(1L);
        PaymentService.pay(paid1, List.of(new Cup(1L, "D01", Size.L, Ice.LESS, "PEARL", 2200)));

        Order paid2 = new Order(2L);
        PaymentService.pay(paid2, List.of(new Cup(2L, "D02", Size.M, Ice.NORMAL, "", 1600)));

        Order openOrder = new Order(1L);
        Order cancelledOrder = new Order(1L);
        PaymentService.cancel(cancelledOrder);

        OrderRepository orders = mock(OrderRepository.class);
        when(orders.findAll()).thenReturn(List.of(paid1, openOrder, cancelledOrder, paid2));

        ReportService service = new ReportService(orders);
        ReportResponse report = service.getReport();

        assertEquals(3800L, report.revenueFen());
        assertEquals(2L, report.paidOrders());
    }

    @Test
    void returnsZeroWhenNoPaidOrdersExist() {
        OrderRepository orders = mock(OrderRepository.class);
        when(orders.findAll()).thenReturn(Collections.emptyList());

        ReportService service = new ReportService(orders);
        ReportResponse report = service.getReport();

        assertEquals(0L, report.revenueFen());
        assertEquals(0L, report.paidOrders());
    }
}
