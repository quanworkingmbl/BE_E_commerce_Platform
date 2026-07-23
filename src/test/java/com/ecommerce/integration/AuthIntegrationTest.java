package com.ecommerce.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AuthIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void registerAndLogin() {
        String email = "customer" + System.currentTimeMillis() + "@test.com";
        Map<String, Object> registerBody = Map.of(
                "email", email,
                "password", "Password@123",
                "fullName", "Test Customer"
        );

        ResponseEntity<Map> registerResponse = restTemplate.postForEntity(
                "/api/v1/auth/register", registerBody, Map.class);
        assertThat(registerResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(registerResponse.getBody()).isNotNull();
        assertThat(registerResponse.getBody().get("success")).isEqualTo(true);

        Map<String, Object> loginBody = Map.of("email", email, "password", "Password@123");
        ResponseEntity<Map> loginResponse = restTemplate.postForEntity(
                "/api/v1/auth/login", loginBody, Map.class);
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResponse.getBody()).isNotNull();

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) loginResponse.getBody().get("data");
        assertThat(data.get("accessToken")).isNotNull();
    }
}
