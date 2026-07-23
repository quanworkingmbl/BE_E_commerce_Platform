package com.ecommerce.module.returnrequest.mapper;

import com.ecommerce.module.returnrequest.dto.ReturnDetailResponse;
import com.ecommerce.module.returnrequest.dto.ReturnSummaryResponse;
import com.ecommerce.module.returnrequest.entity.ReturnRequest;

public final class ReturnMapper {

    private ReturnMapper() {
    }

    public static ReturnSummaryResponse toSummary(ReturnRequest request) {
        return ReturnSummaryResponse.builder()
                .id(request.getId())
                .orderId(request.getOrder().getId())
                .orderNumber(request.getOrder().getOrderNumber())
                .customerEmail(request.getUser().getEmail())
                .customerName(request.getUser().getFullName())
                .status(request.getStatus().name())
                .reason(request.getReason())
                .adminNote(request.getAdminNote())
                .refundAmount(request.getRefundAmount())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }

    public static ReturnDetailResponse toDetail(ReturnRequest request) {
        return ReturnDetailResponse.builder()
                .id(request.getId())
                .orderId(request.getOrder().getId())
                .orderNumber(request.getOrder().getOrderNumber())
                .customerEmail(request.getUser().getEmail())
                .customerName(request.getUser().getFullName())
                .status(request.getStatus().name())
                .reason(request.getReason())
                .adminNote(request.getAdminNote())
                .refundAmount(request.getRefundAmount())
                .items(request.getItems().stream()
                        .map(item -> ReturnDetailResponse.ReturnItemResponse.builder()
                                .orderItemId(item.getOrderItem().getId())
                                .productName(item.getOrderItem().getProductName())
                                .sku(item.getOrderItem().getSku())
                                .quantity(item.getQuantity())
                                .itemReason(item.getItemReason())
                                .build())
                        .toList())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}
