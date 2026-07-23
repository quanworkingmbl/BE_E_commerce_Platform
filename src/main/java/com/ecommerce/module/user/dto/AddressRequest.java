package com.ecommerce.module.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressRequest {

    @NotBlank
    private String recipientName;

    @NotBlank
    private String phone;

    private String province;
    private String district;
    private String ward;

    @NotBlank
    private String addressLine;

    private Boolean isDefault;
}
