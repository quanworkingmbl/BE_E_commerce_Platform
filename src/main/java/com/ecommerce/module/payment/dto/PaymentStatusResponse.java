package com.ecommerce.module.payment.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentStatusResponse {
    Long orderId;
    String orderNumber;
    String orderStatus;
    String paymentStatus;
    String transactionStatus;
    String txnRef;
    boolean paid;
}
