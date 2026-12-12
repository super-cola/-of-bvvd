package com.bubbletea.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import com.bubbletea.service.OrderQueryService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CustomerOrderHistoryController.class)
@Import(OwnerSecurityConfig.class)
class CustomerOrderHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderQueryService orderQueryService;

    @Test
    void historyReturnsCustomerOrdersNewestFirst() throws Exception {
        CupResponse cup = new CupResponse(
                12L, "D05", "Taro Latte", Size.L, Ice.LESS, List.of("PEARL"), 2200);
        OrderResponse newer = new OrderResponse(
                9L, 1L, OrderStatus.PAID, List.of(cup), 2200, 220, 1980, Promotion.STUDENT,
                LocalDateTime.of(2026, 12, 10, 15, 0));
        OrderResponse older = new OrderResponse(
                3L, 1L, OrderStatus.CANCELLED, List.of(), 0, 0, 0, Promotion.NONE,
                LocalDateTime.of(2026, 12, 8, 12, 0));
        when(orderQueryService.findByCustomerId(1L)).thenReturn(List.of(newer, older));

        mockMvc.perform(get("/api/customers/1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9))
                .andExpect(jsonPath("$[0].status").value("PAID"))
                .andExpect(jsonPath("$[0].cups[0].drinkName").value("Taro Latte"))
                .andExpect(jsonPath("$[1].id").value(3));
    }

    @Test
    void historyReturns404WhenCustomerMissing() throws Exception {
        when(orderQueryService.findByCustomerId(999L))
                .thenThrow(new BusinessException(404, "UNKNOWN_CUSTOMER", "Customer 999 does not exist"));

        mockMvc.perform(get("/api/customers/999/orders"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("UNKNOWN_CUSTOMER"));
    }
}
