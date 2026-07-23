package com.ecommerce.module.notification.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class NotificationResponse {
    Long id;
    String title;
    String message;
    String category;
    String referenceType;
    Long referenceId;
    String actionUrl;
    boolean read;
    Instant createdAt;
}
