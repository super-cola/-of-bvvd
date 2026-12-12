package com.bubbletea.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bubbletea.config.OwnerSecurityConfig;
import com.bubbletea.dto.CupResponse;
import com.bubbletea.dto.OrderResponse;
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

@WebMvcTest(OrderQueryController.class)
@Import(OwnerSecurityConfig.class)
class OrderQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderQueryService orderQueryService;

    private static OrderResponse sampleOrder(long id, OrderStatus status, Promotion promotion) {
        CupResponse cup = new CupResponse(
                10L, "D01", "Pearl Milk Tea", Size.L, Ice.LESS, List.of("PEARL", "PUDDING"), 2200);
        return new OrderResponse(
                id,
                1L,
                status,
                List.of(cup),
                2200,
                promotion == Promotion.STUDENT ? 220 : 0,
                promotion == Promotion.STUDENT ? 1980 : 2200,
                promotion,
                LocalDateTime.of(2026, 12, 10, 14, 0));
    }

    @Test
    void listAllReturnsOrdersAndCupJson() throws Exception {
        when(orderQueryService.findAll())
                .thenReturn(List.of(sampleOrder(1L, OrderStatus.PAID, Promotion.STUDENT)));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("PAID"))
                .andExpect(jsonPath("$[0].promotion").value("STUDENT"))
                .andExpect(jsonPath("$[0].totalFen").value(1980))
                .andExpect(jsonPath("$[0].cups[0].drinkName").value("Pearl Milk Tea"))
                .andExpect(jsonPath("$[0].cups[0].toppings[0]").value("PEARL"));

        verify(orderQueryService).findAll();
    }

    @Test
    void listByStatusFiltersThroughService() throws Exception {
        when(orderQueryService.findByStatus(OrderStatus.NEW))
                .thenReturn(List.of(sampleOrder(2L, OrderStatus.NEW, Promotion.NONE)));

        mockMvc.perform(get("/api/orders").param("status", "NEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].status").value("NEW"));

        verify(orderQueryService).findByStatus(OrderStatus.NEW);
    }

    @Test
    void listWithInvalidStatusReturnsBadRequestInvalidData() throws Exception {
        mockMvc.perform(get("/api/orders").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("INVALID_DATA"));
    }
}
