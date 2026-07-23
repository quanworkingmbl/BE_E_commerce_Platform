package com.ecommerce.module.user.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.user.dto.AdminUserResponse;
import com.ecommerce.module.user.dto.UpdateAdminUserRequest;
import com.ecommerce.module.user.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public ApiResponse<PageResponse<AdminUserResponse>> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search) {
        return ApiResponse.ok(adminUserService.list(search, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminUserResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok(adminUserService.getById(id));
    }

    @PatchMapping("/{id}")
    public ApiResponse<AdminUserResponse> update(@PathVariable Long id, @RequestBody UpdateAdminUserRequest request) {
        return ApiResponse.ok(adminUserService.update(id, request));
    }
}
