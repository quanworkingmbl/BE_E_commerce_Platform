package com.ecommerce.module.order.dto;

import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class OrderDetailResponse {

    private Long id;
    private String orderNumber;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String couponCode;
    private String shippingMethodName;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private String note;
    private String customerEmail;
    private List<OrderItemResponse> items;
    private List<OrderStatusHistoryResponse> statusHistory;
    private Instant createdAt;
    private Instant updatedAt;
}
