package com.ecommerce.module.settings.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.settings.dto.SettingsResponse;
import com.ecommerce.module.settings.dto.UpdateSettingsRequest;
import com.ecommerce.module.settings.service.SettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/settings")
@RequiredArgsConstructor
public class AdminSettingsController {

    private final SettingsService settingsService;

    @GetMapping
    public ApiResponse<SettingsResponse> get() {
        return ApiResponse.ok(settingsService.getSettings());
    }

    @PutMapping
    public ApiResponse<SettingsResponse> update(@Valid @RequestBody UpdateSettingsRequest request) {
        return ApiResponse.ok(settingsService.updateSettings(request));
    }
}
