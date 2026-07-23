package com.ecommerce.module.settings.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSettingsRequest {

    @NotBlank
    private String siteName;

    @NotBlank
    @Email
    private String supportEmail;

    @Min(5)
    @Max(120)
    private int paymentExpiryMinutes;

    @Min(1)
    @Max(1000)
    private int lowStockDefaultThreshold;
}
