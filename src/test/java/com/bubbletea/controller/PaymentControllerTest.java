package com.bubbletea.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bubbletea.config.OwnerSecurityConfig;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
import com.bubbletea.exception.BusinessException;
import com.bubbletea.model.Ice;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.model.Promotion;
import com.bubbletea.model.Size;
import com.bubbletea.service.PaymentService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PaymentController.class)
@Import(OwnerSecurityConfig.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @Test
    void payReturnsPaidOrderWithPromotionTotals() throws Exception {
        CupResponse cup = new CupResponse(
                10L, "D01", "Pearl Milk Tea", Size.L, Ice.LESS, List.of("PEARL", "PUDDING"), 2200);
        OrderResponse paid = new OrderResponse(
                1L, 1L, OrderStatus.PAID, List.of(cup), 2200, 220, 1980, Promotion.STUDENT,
                LocalDateTime.of(2026, 12, 10, 14, 5));
        when(paymentService.pay(1L)).thenReturn(paid);

        mockMvc.perform(post("/api/orders/1/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.subtotalFen").value(2200))
                .andExpect(jsonPath("$.discountFen").value(220))
                .andExpect(jsonPath("$.totalFen").value(1980))
                .andExpect(jsonPath("$.promotion").value("STUDENT"));
    }

    @Test
    void payUnknownOrderReturns404JsonError() throws Exception {
        when(paymentService.pay(999L))
                .thenThrow(new BusinessException(404, "UNKNOWN_ORDER", "Order 999 not found"));

        mockMvc.perform(post("/api/orders/999/pay"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("UNKNOWN_ORDER"));
    }

    @Test
    void payEmptyOrNonNewOrderReturns400InvalidState() throws Exception {
        when(paymentService.pay(2L))
                .thenThrow(new BusinessException(400, "INVALID_STATE", "Order has no cups"));

        mockMvc.perform(post("/api/orders/2/pay"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("INVALID_STATE"));
    }

    @Test
    void cancelReturnsCancelledOrder() throws Exception {
        OrderResponse cancelled = new OrderResponse(
                3L, 1L, OrderStatus.CANCELLED, List.of(), 0, 0, 0, Promotion.NONE,
                LocalDateTime.of(2026, 12, 10, 14, 10));
        when(paymentService.cancel(3L)).thenReturn(cancelled);

        mockMvc.perform(post("/api/orders/3/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.promotion").value("NONE"));
    }

    @Test
    void cancelUnknownOrderReturns404JsonError() throws Exception {
        when(paymentService.cancel(999L))
                .thenThrow(new BusinessException(404, "UNKNOWN_ORDER", "Order 999 not found"));

        mockMvc.perform(post("/api/orders/999/cancel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("UNKNOWN_ORDER"));
    }
}
