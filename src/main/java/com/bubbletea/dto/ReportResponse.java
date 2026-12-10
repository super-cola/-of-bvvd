package com.bubbletea.dto;

/**
 * Response body of GET /api/report summarizing paid orders.
 */
public record ReportResponse(long revenueFen, long paidOrders) {
}
