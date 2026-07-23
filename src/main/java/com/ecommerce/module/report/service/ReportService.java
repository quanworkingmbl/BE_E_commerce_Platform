package com.ecommerce.module.report.service;

import com.ecommerce.module.report.dto.*;
import com.ecommerce.module.report.repository.ReportAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final ReportAnalyticsRepository reportAnalyticsRepository;

    public DashboardSummaryResponse getSummary(Instant from, Instant to) {
        BigDecimal revenue = reportAnalyticsRepository.sumCompletedPayments(from, to);
        if (revenue == null) {
            revenue = BigDecimal.ZERO;
        }
        return DashboardSummaryResponse.builder()
                .totalRevenue(revenue)
                .totalOrders(reportAnalyticsRepository.countOrders(from, to))
                .pendingOrders(reportAnalyticsRepository.countPendingOrders())
                .totalCustomers(reportAnalyticsRepository.countDistinctCustomers())
                .lowStockCount(reportAnalyticsRepository.countLowStock())
                .build();
    }

    public List<RevenueByMonthItem> getRevenueByMonth(int year) {
        List<RevenueByMonthItem> items = new ArrayList<>();
        for (Object[] row : reportAnalyticsRepository.revenueByMonth(year)) {
            items.add(RevenueByMonthItem.builder()
                    .month((String) row[0])
                    .revenue(row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO)
                    .orderCount(row[2] != null ? ((Number) row[2]).longValue() : 0L)
                    .build());
        }
        return items;
    }

    @Cacheable(value = "topProducts", key = "#from + '-' + #to + '-' + #limit")
    public List<TopProductItem> getTopProducts(Instant from, Instant to, int limit) {
        List<TopProductItem> items = new ArrayList<>();
        for (Object[] row : reportAnalyticsRepository.topProducts(from, to, limit)) {
            items.add(TopProductItem.builder()
                    .productName((String) row[0])
                    .sku((String) row[1])
                    .quantitySold(row[2] != null ? ((Number) row[2]).longValue() : 0L)
                    .revenue(row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO)
                    .build());
        }
        return items;
    }

    public List<LowStockReportItem> getLowStock(int limit) {
        List<LowStockReportItem> items = new ArrayList<>();
        for (Object[] row : reportAnalyticsRepository.lowStockItems(limit)) {
            items.add(LowStockReportItem.builder()
                    .variantId(((Number) row[0]).longValue())
                    .sku((String) row[1])
                    .productName((String) row[2])
                    .stockQuantity(row[3] != null ? ((Number) row[3]).intValue() : 0)
                    .lowStockThreshold(row[4] != null ? ((Number) row[4]).intValue() : 0)
                    .build());
        }
        return items;
    }
}
