package com.ecommerce.module.user.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.user.dto.ChangePasswordRequest;
import com.ecommerce.module.user.dto.UpdateProfileRequest;
import com.ecommerce.module.user.dto.UserProfileResponse;
import com.ecommerce.module.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ApiResponse<UserProfileResponse> me() {
        return ApiResponse.ok(userService.getCurrentUser());
    }

    @PatchMapping("/me")
    @Operation(summary = "Update current user profile")
    public ApiResponse<UserProfileResponse> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(userService.updateProfile(request), "Profile updated");
    }

    @PatchMapping("/me/password")
    @Operation(summary = "Change password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ApiResponse.ok(null, "Password changed");
    }
}
