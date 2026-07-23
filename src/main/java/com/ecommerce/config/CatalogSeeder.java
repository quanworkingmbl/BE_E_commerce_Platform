package com.ecommerce.config;

import com.ecommerce.module.catalog.entity.*;
import com.ecommerce.module.catalog.enums.ProductStatus;
import com.ecommerce.module.catalog.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class CatalogSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }
        Category electronics = categoryRepository.save(Category.builder()
                .name("Điện tử").slug("dien-tu").sortOrder(1).active(true).build());
        Category fashion = categoryRepository.save(Category.builder()
                .name("Thời trang").slug("thoi-trang").sortOrder(2).active(true).build());
        categoryRepository.save(Category.builder()
                .name("Điện thoại").slug("dien-thoai").parent(electronics).sortOrder(1).active(true).build());

        Brand apple = brandRepository.save(Brand.builder()
                .name("Apple").slug("apple").active(true).build());
        Brand nike = brandRepository.save(Brand.builder()
                .name("Nike").slug("nike").active(true).build());

        Product phone = Product.builder()
                .name("iPhone 15")
                .slug("iphone-15")
                .description("Smartphone cao cấp")
                .category(electronics)
                .brand(apple)
                .status(ProductStatus.ACTIVE)
                .build();
        phone.getVariants().add(ProductVariant.builder()
                .product(phone).sku("IP15-128-BLK").color("Black")
                .price(new BigDecimal("24990000")).stockQuantity(50).active(true).build());
        phone.getImages().add(ProductImage.builder()
                .product(phone).url("/uploads/sample/iphone15.jpg")
                .altText("iPhone 15").sortOrder(0).primary(true).build());
        productRepository.save(phone);

        Product shoes = Product.builder()
                .name("Nike Air Max")
                .slug("nike-air-max")
                .description("Giày thể thao")
                .category(fashion)
                .brand(nike)
                .status(ProductStatus.ACTIVE)
                .build();
        shoes.getVariants().add(ProductVariant.builder()
                .product(shoes).sku("NK-AM-42").size("42").color("White")
                .price(new BigDecimal("3290000")).stockQuantity(30).active(true).build());
        productRepository.save(shoes);

        log.info("Seeded catalog sample data");
    }
}
