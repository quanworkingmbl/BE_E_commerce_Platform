package com.ecommerce.config;

import com.ecommerce.module.promotion.entity.Coupon;
import com.ecommerce.module.promotion.enums.DiscountType;
import com.ecommerce.module.promotion.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@Order(3)
@Profile({"local", "docker", "postgres"})
@RequiredArgsConstructor
public class PromoSeeder implements CommandLineRunner {

    private final CouponRepository couponRepository;

    @Override
    public void run(String... args) {
        if (couponRepository.count() > 0) {
            return;
        }

        Instant now = Instant.now();

        couponRepository.save(Coupon.builder()
                .code("WELCOME10")
                .name("Giảm 10% cho đơn đầu")
                .description("Áp dụng cho đơn từ 200.000đ")
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(BigDecimal.valueOf(10))
                .minOrderAmount(BigDecimal.valueOf(200_000))
                .maxDiscountAmount(BigDecimal.valueOf(100_000))
                .usageLimit(1000)
                .usageLimitPerUser(1)
                .startDate(now.minus(1, ChronoUnit.DAYS))
                .endDate(now.plus(365, ChronoUnit.DAYS))
                .active(true)
                .build());

        couponRepository.save(Coupon.builder()
                .code("SAVE50K")
                .name("Giảm 50.000đ")
                .description("Áp dụng cho đơn từ 500.000đ")
                .discountType(DiscountType.FIXED)
                .discountValue(BigDecimal.valueOf(50_000))
                .minOrderAmount(BigDecimal.valueOf(500_000))
                .usageLimit(500)
                .startDate(now.minus(1, ChronoUnit.DAYS))
                .endDate(now.plus(180, ChronoUnit.DAYS))
                .active(true)
                .build());
    }
}
