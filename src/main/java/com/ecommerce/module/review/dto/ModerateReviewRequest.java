package com.ecommerce.module.review.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModerateReviewRequest {

    @NotNull
    private String status;

    private String adminNote;
}
