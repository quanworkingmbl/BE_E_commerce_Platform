package com.ecommerce.scheduler;

import com.ecommerce.config.PaymentProperties;
import com.ecommerce.module.order.entity.Order;
import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.repository.OrderRepository;
import com.ecommerce.module.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentExpiryScheduler {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final PaymentProperties paymentProperties;

    @Scheduled(fixedDelayString = "${app.payment.scheduler-delay-ms:60000}")
    public void cancelExpiredPendingPayments() {
        Instant cutoff = Instant.now().minus(paymentProperties.getExpiryMinutes(), ChronoUnit.MINUTES);
        List<Order> expired = orderRepository.findByStatusAndCreatedAtBefore(OrderStatus.PENDING_PAYMENT, cutoff);
        if (expired.isEmpty()) {
            return;
        }
        log.info("Cancelling {} expired PENDING_PAYMENT orders", expired.size());
        for (Order order : expired) {
            try {
                orderService.expireUnpaidOrder(order.getId());
            } catch (Exception e) {
                log.error("Failed to expire order {}: {}", order.getOrderNumber(), e.getMessage());
            }
        }
    }
}
