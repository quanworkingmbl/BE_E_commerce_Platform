package com.ecommerce.module.notification.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UnreadCountResponse {
    long unreadCount;
}
