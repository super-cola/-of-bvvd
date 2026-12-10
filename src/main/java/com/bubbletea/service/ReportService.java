package com.bubbletea.service;

import com.bubbletea.dto.ReportResponse;
import com.bubbletea.model.Order;
import com.bubbletea.model.OrderStatus;
import com.bubbletea.repository.OrderRepository;
import org.springframework.stereotype.Service;

/**
 * Aggregates revenue and paid order count across all PAID orders.
 */
@Service
public class ReportService {

    private final OrderRepository orders;

    public ReportService(OrderRepository orders) {
        this.orders = orders;
    }

    public ReportResponse getReport() {
        long revenueFen = 0;
        long paidOrders = 0;
        for (Order order : orders.findAll()) {
            if (order.getStatus() == OrderStatus.PAID) {
                revenueFen += order.getTotalFen();
                paidOrders++;
            }
        }
        return new ReportResponse(revenueFen, paidOrders);
    }
}
