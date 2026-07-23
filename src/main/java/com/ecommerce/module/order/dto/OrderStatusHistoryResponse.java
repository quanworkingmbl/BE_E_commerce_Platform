package com.ecommerce.module.order.dto;

import com.ecommerce.module.order.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class OrderStatusHistoryResponse {

    private OrderStatus status;
    private String note;
    private String actorEmail;
    private Instant createdAt;
}
