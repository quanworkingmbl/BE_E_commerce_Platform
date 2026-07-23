package com.ecommerce.module.user.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Set;

@Value
@Builder
public class AdminUserResponse {
    Long id;
    String email;
    String fullName;
    String phone;
    boolean enabled;
    Set<String> roles;
    Instant createdAt;
}
