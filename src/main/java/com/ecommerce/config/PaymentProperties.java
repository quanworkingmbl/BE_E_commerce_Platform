package com.ecommerce.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.payment")
public class PaymentProperties {

    private String provider = "VNPAY";
    private int expiryMinutes = 15;
    private Vnpay vnpay = new Vnpay();

    @Getter
    @Setter
    public static class Vnpay {
        private String tmnCode = "DEMOV210";
        private String hashSecret = "RAOEXHYVSDDIIENYWSLDIYYCNGXEVHLW";
        private String payUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
        private String returnUrl = "http://localhost:8080/api/v1/payments/vnpay/return";
        private String ipnUrl = "http://localhost:8080/api/v1/payments/vnpay/ipn";
        private String version = "2.1.0";
        private String command = "pay";
        private String currCode = "VND";
        private String locale = "vn";
        private String orderType = "other";
    }
}
