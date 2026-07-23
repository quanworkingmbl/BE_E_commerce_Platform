package com.ecommerce.module.settings.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SettingsResponse {
    String siteName;
    String supportEmail;
    int paymentExpiryMinutes;
    int lowStockDefaultThreshold;
}
