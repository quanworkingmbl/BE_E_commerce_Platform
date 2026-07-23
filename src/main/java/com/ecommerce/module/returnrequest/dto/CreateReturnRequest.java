package com.ecommerce.module.returnrequest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateReturnRequest {

    @NotNull
    private Long orderId;

    @NotBlank
    private String reason;

    @NotEmpty
    @Valid
    private List<ReturnItemRequest> items;

    @Getter
    @Setter
    public static class ReturnItemRequest {
        @NotNull
        private Long orderItemId;

        @NotNull
        @Positive
        private Integer quantity;

        private String itemReason;
    }
}
