package com.ecommerce.module.shipping.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.catalog.entity.ProductVariant;
import com.ecommerce.module.order.mapper.OrderMapper;
import com.ecommerce.module.shipping.dto.ShippingMethodResponse;
import com.ecommerce.module.shipping.entity.ShippingMethod;
import com.ecommerce.module.shipping.repository.ShippingMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShippingService {

    private final ShippingMethodRepository shippingMethodRepository;

    @Transactional(readOnly = true)
    public List<ShippingMethodResponse> listActive() {
        return shippingMethodRepository.findByActiveTrueOrderBySortOrderAsc().stream()
                .map(OrderMapper::toShippingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShippingMethod getActiveMethod(Long id) {
        ShippingMethod method = shippingMethodRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Shipping method not found"));
        if (!method.isActive()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Shipping method is not available");
        }
        return method;
    }

    public BigDecimal calculateFee(ShippingMethod method, BigDecimal totalWeightKg) {
        BigDecimal weight = totalWeightKg != null ? totalWeightKg : BigDecimal.ZERO;
        BigDecimal variable = method.getFeePerKg().multiply(weight);
        return method.getBaseFee().add(variable).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateWeightKg(List<ProductVariant> variants, List<Integer> quantities) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < variants.size(); i++) {
            ProductVariant v = variants.get(i);
            if (v.getWeight() != null) {
                total = total.add(v.getWeight().multiply(BigDecimal.valueOf(quantities.get(i))));
            }
        }
        return total;
    }
}
