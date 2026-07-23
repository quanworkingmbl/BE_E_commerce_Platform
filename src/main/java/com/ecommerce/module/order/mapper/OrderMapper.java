package com.ecommerce.module.order.mapper;

import com.ecommerce.module.order.dto.*;
import com.ecommerce.module.order.entity.Order;
import com.ecommerce.module.order.entity.OrderItem;
import com.ecommerce.module.order.entity.OrderStatusHistory;
import com.ecommerce.module.shipping.dto.ShippingMethodResponse;
import com.ecommerce.module.shipping.entity.ShippingMethod;
import com.ecommerce.module.user.dto.AddressResponse;
import com.ecommerce.module.user.entity.UserAddress;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static AddressResponse toAddressResponse(UserAddress address) {
        return AddressResponse.builder()
                .id(address.getId())
                .recipientName(address.getRecipientName())
                .phone(address.getPhone())
                .province(address.getProvince())
                .district(address.getDistrict())
                .ward(address.getWard())
                .addressLine(address.getAddressLine())
                .fullAddress(address.formatFullAddress())
                .isDefault(address.isDefault())
                .createdAt(address.getCreatedAt())
                .build();
    }

    public static ShippingMethodResponse toShippingResponse(ShippingMethod method) {
        return ShippingMethodResponse.builder()
                .id(method.getId())
                .code(method.getCode())
                .name(method.getName())
                .description(method.getDescription())
                .baseFee(method.getBaseFee())
                .feePerKg(method.getFeePerKg())
                .estimatedDays(method.getEstimatedDays())
                .build();
    }

    public static OrderSummaryResponse toSummary(Order order) {
        int itemCount = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        return OrderSummaryResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .paymentStatus(order.getPaymentStatus())
                .totalAmount(order.getTotalAmount())
                .itemCount(itemCount)
                .recipientName(order.getRecipientName())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public static OrderDetailResponse toDetail(Order order) {
        return OrderDetailResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .paymentStatus(order.getPaymentStatus())
                .subtotal(order.getSubtotal())
                .shippingFee(order.getShippingFee())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .couponCode(order.getCouponCode())
                .shippingMethodName(order.getShippingMethodName())
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .shippingAddress(order.getShippingAddress())
                .note(order.getNote())
                .customerEmail(order.getUser().getEmail())
                .items(order.getItems().stream().map(OrderMapper::toItemResponse).toList())
                .statusHistory(order.getStatusHistory().stream().map(OrderMapper::toHistoryResponse).toList())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public static OrderItemResponse toItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .variantId(item.getVariant() != null ? item.getVariant().getId() : null)
                .productName(item.getProductName())
                .sku(item.getSku())
                .variantLabel(item.getVariantLabel())
                .imageUrl(item.getImageUrl())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .lineTotal(item.getLineTotal())
                .build();
    }

    public static OrderStatusHistoryResponse toHistoryResponse(OrderStatusHistory history) {
        return OrderStatusHistoryResponse.builder()
                .status(history.getStatus())
                .note(history.getNote())
                .actorEmail(history.getActorEmail())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
