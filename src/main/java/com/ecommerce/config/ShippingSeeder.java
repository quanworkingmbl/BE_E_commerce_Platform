package com.ecommerce.config;

import com.ecommerce.module.shipping.entity.ShippingMethod;
import com.ecommerce.module.shipping.repository.ShippingMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Order(4)
@Profile({"local", "docker", "postgres"})
@RequiredArgsConstructor
public class ShippingSeeder implements CommandLineRunner {

    private final ShippingMethodRepository shippingMethodRepository;

    @Override
    public void run(String... args) {
        if (shippingMethodRepository.count() > 0) {
            return;
        }

        shippingMethodRepository.save(ShippingMethod.builder()
                .code("STANDARD")
                .name("Giao hàng tiêu chuẩn")
                .description("Giao trong 3-5 ngày")
                .baseFee(BigDecimal.valueOf(30_000))
                .feePerKg(BigDecimal.valueOf(5_000))
                .estimatedDays(5)
                .sortOrder(1)
                .active(true)
                .build());

        shippingMethodRepository.save(ShippingMethod.builder()
                .code("EXPRESS")
                .name("Giao hàng nhanh")
                .description("Giao trong 1-2 ngày")
                .baseFee(BigDecimal.valueOf(50_000))
                .feePerKg(BigDecimal.valueOf(8_000))
                .estimatedDays(2)
                .sortOrder(2)
                .active(true)
                .build());
    }
}
