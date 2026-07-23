package com.ecommerce.module.payment.mapper;

import com.ecommerce.module.payment.dto.PaymentSummaryResponse;
import com.ecommerce.module.payment.entity.Payment;

public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static PaymentSummaryResponse toSummary(Payment payment) {
        return PaymentSummaryResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrder().getId())
                .orderNumber(payment.getOrder().getOrderNumber())
                .amount(payment.getAmount())
                .provider(payment.getProvider().name())
                .status(payment.getStatus().name())
                .txnRef(payment.getTxnRef())
                .gatewayTransactionNo(payment.getGatewayTransactionNo())
                .gatewayResponseCode(payment.getGatewayResponseCode())
                .gatewayBankCode(payment.getGatewayBankCode())
                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
