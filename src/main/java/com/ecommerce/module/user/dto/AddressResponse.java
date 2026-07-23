package com.ecommerce.module.user.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AddressResponse {

    private Long id;
    private String recipientName;
    private String phone;
    private String province;
    private String district;
    private String ward;
    private String addressLine;
    private String fullAddress;
    private boolean isDefault;
    private Instant createdAt;
}
