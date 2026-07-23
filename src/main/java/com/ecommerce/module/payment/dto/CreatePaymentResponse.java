package com.ecommerce.module.payment.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CreatePaymentResponse {
    Long paymentId;
    Long orderId;
    String orderNumber;
    String txnRef;
    String paymentUrl;
    String status;
}
