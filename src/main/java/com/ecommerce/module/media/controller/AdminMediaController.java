package com.ecommerce.module.media.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.media.dto.MediaUploadResponse;
import com.ecommerce.module.media.service.MediaStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/admin/media")
@RequiredArgsConstructor
@Tag(name = "Admin Media")
public class AdminMediaController {

    private final MediaStorageService mediaStorageService;

    @PostMapping("/upload")
    @Operation(summary = "Upload image file")
    public ApiResponse<MediaUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(mediaStorageService.store(file), "Upload successful");
    }
}
