package com.bubbletea.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bubbletea.config.CorsConfig;
import com.bubbletea.config.OwnerSecurityConfig;
import com.bubbletea.dto.ReportResponse;
import com.bubbletea.service.ReportService;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = ReportController.class, properties = "BUBBLETEA_OWNER_PASSWORD=report-test-password")
@Import({OwnerSecurityConfig.class, CorsConfig.class})
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @Test
    void reportReturnsRevenueAndPaidOrderCountForTheOwner() throws Exception {
        when(reportService.getReport()).thenReturn(new ReportResponse(26100L, 8L));

        mockMvc.perform(get("/api/report").header(HttpHeaders.AUTHORIZATION, basic("owner:report-test-password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revenueFen").value(26100))
                .andExpect(jsonPath("$.paidOrders").value(8));
    }

    @Test
    void anonymousRequestsReceiveTheLoginChallenge() throws Exception {
        mockMvc.perform(get("/api/report"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists(HttpHeaders.WWW_AUTHENTICATE))
                .andExpect(jsonPath("$.error").value("OWNER_AUTH_REQUIRED"));
        verifyNoInteractions(reportService);
    }

    @Test
    void wrongPasswordFromTheShopReceivesAnInlineError() throws Exception {
        mockMvc.perform(get("/api/report")
                        .header(HttpHeaders.AUTHORIZATION, basic("owner:wrong"))
                        .header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.WWW_AUTHENTICATE))
                .andExpect(jsonPath("$.error").value("OWNER_AUTH_REQUIRED"));
        verifyNoInteractions(reportService);
    }

    @Test
    void standaloneFrontendCanSendAuthorizationAfterAPreflight() throws Exception {
        mockMvc.perform(options("/api/report")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5500")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,x-requested-with"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5500"));
        verifyNoInteractions(reportService);
    }

    private String basic(String credentials) {
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
