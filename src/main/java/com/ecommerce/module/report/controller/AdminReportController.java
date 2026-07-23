package com.ecommerce.module.report.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.report.dto.*;
import com.ecommerce.module.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping("/summary")
    public ApiResponse<DashboardSummaryResponse> summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ApiResponse.ok(reportService.getSummary(from, to));
    }

    @GetMapping("/revenue/month")
    public ApiResponse<List<RevenueByMonthItem>> revenueByMonth(@RequestParam(defaultValue = "2026") int year) {
        return ApiResponse.ok(reportService.getRevenueByMonth(year));
    }

    @GetMapping("/top-products")
    public ApiResponse<List<TopProductItem>> topProducts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.ok(reportService.getTopProducts(from, to, limit));
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<LowStockReportItem>> lowStock(@RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.ok(reportService.getLowStock(limit));
    }
}
