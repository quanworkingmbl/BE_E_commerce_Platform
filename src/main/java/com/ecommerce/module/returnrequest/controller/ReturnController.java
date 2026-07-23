package com.ecommerce.module.returnrequest.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.module.returnrequest.dto.CreateReturnRequest;
import com.ecommerce.module.returnrequest.dto.ReturnDetailResponse;
import com.ecommerce.module.returnrequest.dto.ReturnSummaryResponse;
import com.ecommerce.module.returnrequest.service.ReturnRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/returns")
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnRequestService returnRequestService;

    @PostMapping
    public ApiResponse<ReturnDetailResponse> create(@Valid @RequestBody CreateReturnRequest request) {
        return ApiResponse.ok(returnRequestService.createReturn(request));
    }

    @GetMapping
    public ApiResponse<PageResponse<ReturnSummaryResponse>> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok(returnRequestService.listUserReturns(pageable));
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<ReturnDetailResponse> cancel(@PathVariable Long id) {
        return ApiResponse.ok(returnRequestService.cancelReturn(id));
    }
}
