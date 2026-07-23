package com.ecommerce.module.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @Size(max = 255)
    private String fullName;

    @Size(max = 30)
    private String phone;

    @Size(max = 500)
    private String avatarUrl;
}
