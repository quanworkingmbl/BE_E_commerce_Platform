package com.ecommerce.module.payment.service;

import com.ecommerce.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
@RequiredArgsConstructor
public class VnpayClient {

    private static final DateTimeFormatter VNPAY_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final PaymentProperties paymentProperties;

    public String buildPaymentUrl(String txnRef, BigDecimal amount, String orderInfo, String clientIp) {
        PaymentProperties.Vnpay cfg = paymentProperties.getVnpay();
        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Amount", String.valueOf(amount.multiply(BigDecimal.valueOf(100)).longValue()));
        params.put("vnp_Command", cfg.getCommand());
        params.put("vnp_CreateDate", LocalDateTime.now().format(VNPAY_DATE_FORMAT));
        params.put("vnp_CurrCode", cfg.getCurrCode());
        params.put("vnp_ExpireDate", LocalDateTime.now().plusMinutes(paymentProperties.getExpiryMinutes())
                .format(VNPAY_DATE_FORMAT));
        params.put("vnp_IpAddr", clientIp != null && !clientIp.isBlank() ? clientIp : "127.0.0.1");
        params.put("vnp_Locale", cfg.getLocale());
        params.put("vnp_OrderInfo", orderInfo);
        params.put("vnp_OrderType", cfg.getOrderType());
        params.put("vnp_ReturnUrl", cfg.getReturnUrl());
        params.put("vnp_TmnCode", cfg.getTmnCode());
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_Version", cfg.getVersion());

        String hashData = buildHashData(params);
        String secureHash = hmacSha512(cfg.getHashSecret(), hashData);
        params.put("vnp_SecureHash", secureHash);

        return cfg.getPayUrl() + "?" + buildQueryString(params);
    }

    public boolean verifyReturnParams(Map<String, String> params) {
        String receivedHash = params.get("vnp_SecureHash");
        if (receivedHash == null || receivedHash.isBlank()) {
            return false;
        }
        Map<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            if ("vnp_SecureHash".equals(key) || "vnp_SecureHashType".equals(key)) {
                continue;
            }
            sorted.put(key, entry.getValue());
        }
        String hashData = buildHashData(sorted);
        String calculated = hmacSha512(paymentProperties.getVnpay().getHashSecret(), hashData);
        return calculated.equalsIgnoreCase(receivedHash);
    }

    public boolean isSuccessResponse(String responseCode) {
        return "00".equals(responseCode);
    }

    private String buildHashData(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append('=').append(entry.getValue()).append('&');
            }
        }
        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private String buildQueryString(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.US_ASCII))
                    .append('=')
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII))
                    .append('&');
        }
        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private String hmacSha512(String key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            byte[] bytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot compute VNPay HMAC", e);
        }
    }
}
