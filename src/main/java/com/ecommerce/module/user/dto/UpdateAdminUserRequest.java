package com.ecommerce.module.user.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UpdateAdminUserRequest {
    private String fullName;
    private String phone;
    private Boolean enabled;
    private Set<String> roles;
}
