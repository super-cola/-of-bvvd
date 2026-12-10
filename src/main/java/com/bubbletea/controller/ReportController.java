package com.bubbletea.controller;

import com.bubbletea.dto.ReportResponse;
import com.bubbletea.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bonus endpoint returning total paid revenue and paid order count.
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public ReportResponse report() {
        return reportService.getReport();
    }
}
