package com.ecommerce.module.order.dto;

import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class OrderSummaryResponse {

    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private BigDecimal totalAmount;
    private int itemCount;
    private String recipientName;
    private Instant createdAt;
}
