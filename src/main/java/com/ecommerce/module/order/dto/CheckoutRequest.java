package com.ecommerce.module.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckoutRequest {

    @NotNull
    private Long addressId;

    @NotNull
    private Long shippingMethodId;

    private String note;
}
