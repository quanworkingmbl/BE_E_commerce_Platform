package com.ecommerce.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void checkoutFailsWithEmptyCart() {
        String email = "checkout" + System.currentTimeMillis() + "@test.com";
        restTemplate.postForEntity("/api/v1/auth/register", Map.of(
                "email", email,
                "password", "Password@123",
                "fullName", "Checkout Test"
        ), Map.class);

        ResponseEntity<Map> loginResponse = restTemplate.postForEntity("/api/v1/auth/login", Map.of(
                "email", email,
                "password", "Password@123"
        ), Map.class);

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) loginResponse.getBody().get("data");
        String token = (String) data.get("accessToken");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Map> checkoutResponse = restTemplate.exchange(
                "/api/v1/orders/checkout",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("addressId", 1, "shippingMethodId", 1), headers),
                Map.class);

        assertThat(checkoutResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
