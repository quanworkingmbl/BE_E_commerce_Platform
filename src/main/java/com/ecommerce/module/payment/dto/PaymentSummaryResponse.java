package com.ecommerce.module.payment.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class PaymentSummaryResponse {
    Long id;
    Long orderId;
    String orderNumber;
    BigDecimal amount;
    String provider;
    String status;
    String txnRef;
    String gatewayTransactionNo;
    String gatewayResponseCode;
    String gatewayBankCode;
    Instant paidAt;
    Instant createdAt;
}
