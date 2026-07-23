package com.ecommerce.module.report.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class DashboardSummaryResponse {
    BigDecimal totalRevenue;
    long totalOrders;
    long pendingOrders;
    long totalCustomers;
    long lowStockCount;
}
