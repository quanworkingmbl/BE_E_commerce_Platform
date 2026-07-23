package com.ecommerce.module.auth.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private final int maxAttempts;
    private final long windowSeconds;
    private final Map<String, AttemptWindow> attempts = new ConcurrentHashMap<>();

    public LoginRateLimiter(
            @Value("${app.login-rate-limit.max-attempts}") int maxAttempts,
            @Value("${app.login-rate-limit.window-seconds}") long windowSeconds
    ) {
        this.maxAttempts = maxAttempts;
        this.windowSeconds = windowSeconds;
    }

    public void checkAllowed(String key) {
        AttemptWindow window = attempts.get(key);
        if (window == null) {
            return;
        }
        window.cleanupExpired(windowSeconds);
        if (window.count >= maxAttempts) {
            throw new BusinessException(ErrorCode.RATE_LIMIT_EXCEEDED);
        }
    }

    public void recordFailure(String key) {
        attempts.compute(key, (k, window) -> {
            AttemptWindow current = window == null ? new AttemptWindow() : window;
            current.cleanupExpired(windowSeconds);
            current.count++;
            current.lastAttempt = Instant.now();
            return current;
        });
    }

    public void reset(String key) {
        attempts.remove(key);
    }

    private static class AttemptWindow {
        private int count;
        private Instant lastAttempt = Instant.now();

        void cleanupExpired(long windowSeconds) {
            if (lastAttempt.plusSeconds(windowSeconds).isBefore(Instant.now())) {
                count = 0;
            }
        }
    }
}
