package com.bubbletea.controller;

import com.bubbletea.dto.ReportResponse;
import com.bubbletea.service.ReportService;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bonus endpoint returning total paid revenue and paid order count.
 */
@RestController
@RequestMapping("/api/report")
@SecurityScheme(name = "ownerBasic", type = SecuritySchemeType.HTTP, scheme = "basic")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    @SecurityRequirement(name = "ownerBasic")
    public ReportResponse report() {
        return reportService.getReport();
    }
}
