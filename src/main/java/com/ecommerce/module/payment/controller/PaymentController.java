package com.ecommerce.module.payment.controller;

import com.ecommerce.common.dto.ApiResponse;
import com.ecommerce.module.payment.dto.CreatePaymentRequest;
import com.ecommerce.module.payment.dto.CreatePaymentResponse;
import com.ecommerce.module.payment.dto.PaymentStatusResponse;
import com.ecommerce.module.payment.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ApiResponse<CreatePaymentResponse> createPayment(
            @Valid @RequestBody CreatePaymentRequest request,
            HttpServletRequest httpRequest) {
        String clientIp = resolveClientIp(httpRequest);
        return ApiResponse.ok(paymentService.createPayment(request.getOrderId(), clientIp));
    }

    @GetMapping("/status/{orderId}")
    public ApiResponse<PaymentStatusResponse> getStatus(@PathVariable Long orderId) {
        return ApiResponse.ok(paymentService.getPaymentStatus(orderId));
    }

    @GetMapping(value = "/vnpay/return", produces = MediaType.TEXT_HTML_VALUE)
    public String vnpayReturn(@RequestParam Map<String, String> params) {
        return paymentService.handleVnpayReturn(params);
    }

    @GetMapping("/vnpay/ipn")
    public String vnpayIpn(@RequestParam Map<String, String> params) {
        return paymentService.handleVnpayIpn(params);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
