package com.ecommerce.module.payment.repository;

import com.ecommerce.module.payment.entity.PaymentWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentWebhookEventRepository extends JpaRepository<PaymentWebhookEvent, Long> {

    Optional<PaymentWebhookEvent> findByIdempotencyKey(String idempotencyKey);
}
