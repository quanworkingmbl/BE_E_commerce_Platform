package com.ecommerce.module.returnrequest.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.returnrequest.dto.ReturnActionRequest;
import com.ecommerce.module.returnrequest.dto.ReturnDetailResponse;
import com.ecommerce.module.returnrequest.dto.ReturnSummaryResponse;
import com.ecommerce.module.returnrequest.enums.ReturnStatus;
import com.ecommerce.module.returnrequest.service.ReturnRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/returns")
@RequiredArgsConstructor
public class AdminReturnController {

    private final ReturnRequestService returnRequestService;

    @GetMapping
    public ApiResponse<PageResponse<ReturnSummaryResponse>> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) ReturnStatus status,
            @RequestParam(required = false) String search) {
        return ApiResponse.ok(returnRequestService.listAdmin(status, search, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<ReturnDetailResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok(returnRequestService.getAdminReturn(id));
    }

    @PatchMapping("/{id}/approve")
    public ApiResponse<ReturnDetailResponse> approve(
            @PathVariable Long id,
            @RequestBody(required = false) ReturnActionRequest request) {
        return ApiResponse.ok(returnRequestService.approve(id, request));
    }

    @PatchMapping("/{id}/reject")
    public ApiResponse<ReturnDetailResponse> reject(
            @PathVariable Long id,
            @RequestBody(required = false) ReturnActionRequest request) {
        return ApiResponse.ok(returnRequestService.reject(id, request));
    }

    @PatchMapping("/{id}/received")
    public ApiResponse<ReturnDetailResponse> received(@PathVariable Long id) {
        return ApiResponse.ok(returnRequestService.markReceived(id));
    }

    @PatchMapping("/{id}/refund")
    public ApiResponse<ReturnDetailResponse> refund(@PathVariable Long id) {
        return ApiResponse.ok(returnRequestService.markRefunded(id));
    }
}
