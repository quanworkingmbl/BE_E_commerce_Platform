package com.ecommerce.module.order.service;

import com.ecommerce.module.notification.service.NotificationService;
import com.ecommerce.config.PaymentProperties;
import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.repository.UserRepository;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.cart.entity.Cart;
import com.ecommerce.module.cart.entity.CartItem;
import com.ecommerce.module.cart.repository.CartRepository;
import com.ecommerce.module.catalog.entity.Product;
import com.ecommerce.module.catalog.entity.ProductImage;
import com.ecommerce.module.catalog.entity.ProductVariant;
import com.ecommerce.module.inventory.service.InventoryService;
import com.ecommerce.module.order.dto.CheckoutRequest;
import com.ecommerce.module.order.dto.OrderDetailResponse;
import com.ecommerce.module.order.dto.OrderSummaryResponse;
import com.ecommerce.module.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.module.order.entity.Order;
import com.ecommerce.module.order.entity.OrderItem;
import com.ecommerce.module.order.entity.OrderStatusHistory;
import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.enums.PaymentStatus;
import com.ecommerce.module.order.mapper.OrderMapper;
import com.ecommerce.module.order.repository.OrderRepository;
import com.ecommerce.module.promotion.service.PromotionService;
import com.ecommerce.module.shipping.entity.ShippingMethod;
import com.ecommerce.module.shipping.service.ShippingService;
import com.ecommerce.module.user.entity.UserAddress;
import com.ecommerce.module.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final AddressService addressService;
    private final ShippingService shippingService;
    private final InventoryService inventoryService;
    private final PromotionService promotionService;
    private final PaymentProperties paymentProperties;
    private final NotificationService notificationService;

    @Transactional
    public OrderDetailResponse checkout(CheckoutRequest request) {
        Long userId = getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "User not found"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR, "Giỏ hàng trống"));
        if (cart.getItems().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Giỏ hàng trống");
        }

        UserAddress address = addressService.getOwnedAddressEntity(request.getAddressId(), userId);
        ShippingMethod shippingMethod = shippingService.getActiveMethod(request.getShippingMethodId());

        BigDecimal subtotal = cart.getItems().stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = BigDecimal.ZERO;
        String couponCode = cart.getCouponCode();
        if (couponCode != null && !couponCode.isBlank()) {
            var validation = promotionService.validateForUser(couponCode, subtotal, userId);
            if (!validation.isValid()) {
                throw new BusinessException(ErrorCode.INVALID_COUPON, validation.getMessage());
            }
            discount = validation.getDiscountAmount();
            couponCode = validation.getCode();
        }

        List<Long> variantIds = cart.getItems().stream()
                .map(i -> i.getVariant().getId())
                .sorted()
                .distinct()
                .toList();

        Map<Long, ProductVariant> lockedVariants = new LinkedHashMap<>();
        for (Long variantId : variantIds) {
            ProductVariant variant = inventoryService.getVariantForUpdate(variantId);
            lockedVariants.put(variantId, variant);
        }

        for (CartItem item : cart.getItems()) {
            ProductVariant variant = lockedVariants.get(item.getVariant().getId());
            if (item.getQuantity() > variant.getStockQuantity()) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK,
                        "Chỉ còn " + variant.getStockQuantity() + " sản phẩm cho SKU " + variant.getSku());
            }
        }

        String orderNumber = generateOrderNumber();
        for (CartItem item : cart.getItems()) {
            inventoryService.reserveStockLocked(
                    item.getVariant().getId(),
                    item.getQuantity(),
                    "Reserve for order " + orderNumber);
        }

        List<ProductVariant> variants = cart.getItems().stream().map(CartItem::getVariant).toList();
        List<Integer> quantities = cart.getItems().stream().map(CartItem::getQuantity).toList();
        BigDecimal weightKg = shippingService.calculateWeightKg(variants, quantities);
        BigDecimal shippingFee = shippingService.calculateFee(shippingMethod, weightKg);
        BigDecimal total = subtotal.subtract(discount).add(shippingFee).max(BigDecimal.ZERO);

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .user(user)
                .status(OrderStatus.PENDING_PAYMENT)
                .paymentStatus(PaymentStatus.UNPAID)
                .subtotal(subtotal)
                .shippingFee(shippingFee)
                .discountAmount(discount)
                .totalAmount(total)
                .couponCode(couponCode)
                .shippingMethod(shippingMethod)
                .shippingMethodName(shippingMethod.getName())
                .recipientName(address.getRecipientName())
                .recipientPhone(address.getPhone())
                .shippingAddress(address.formatFullAddress())
                .note(request.getNote())
                .build();

        for (CartItem cartItem : cart.getItems()) {
            ProductVariant variant = cartItem.getVariant();
            Product product = variant.getProduct();
            order.getItems().add(buildOrderItem(order, cartItem, variant, product));
        }

        order.getStatusHistory().add(OrderStatusHistory.builder()
                .order(order)
                .status(OrderStatus.PENDING_PAYMENT)
                .note("Đặt hàng thành công")
                .actorEmail(user.getEmail())
                .build());

        Order saved = orderRepository.save(order);

        if (couponCode != null && !couponCode.isBlank()) {
            promotionService.recordUsage(couponCode, userId);
        }

        cart.getItems().clear();
        cart.setCouponCode(null);
        cartRepository.save(cart);

        return OrderMapper.toDetail(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> listUserOrders(Pageable pageable) {
        Page<Order> page = orderRepository.findByUserIdOrderByCreatedAtDesc(getCurrentUserId(), pageable);
        return toSummaryPage(page);
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getUserOrder(Long id) {
        Order order = orderRepository.findByIdAndUserId(id, getCurrentUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));
        return OrderMapper.toDetail(order);
    }

    @Transactional
    public void expireUnpaidOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            return;
        }
        cancelOrder(order, "Hết hạn thanh toán (" + paymentProperties.getExpiryMinutes() + " phút)", "system");
    }

    @Transactional
    public OrderDetailResponse cancelUserOrder(Long id) {
        Order order = orderRepository.findByIdAndUserId(id, getCurrentUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.ORDER_NOT_CANCELLABLE, "Chỉ hủy được đơn chưa thanh toán");
        }
        return cancelOrder(order, "Khách hàng hủy đơn", getCurrentActorEmail());
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> listAdminOrders(
            Pageable pageable, OrderStatus status, String search, Instant from, Instant to) {
        Page<Order> page = orderRepository.searchAdmin(status, search, from, to, pageable);
        return toSummaryPage(page);
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getAdminOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));
        return OrderMapper.toDetail(order);
    }

    @Transactional
    public OrderDetailResponse updateAdminStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));
        OrderStatus newStatus = request.getStatus();
        if (!isValidAdminTransition(order.getStatus(), newStatus)) {
            throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS,
                    "Cannot transition from " + order.getStatus() + " to " + newStatus);
        }
        if (newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            releaseOrderStock(order, "Release on cancel " + order.getOrderNumber());
        }
        OrderStatus previousStatus = order.getStatus();
        order.setStatus(newStatus);
        if (newStatus == OrderStatus.CANCELLED) {
            order.setPaymentStatus(PaymentStatus.UNPAID);
        }
        if (newStatus == OrderStatus.SHIPPING && previousStatus != OrderStatus.SHIPPING) {
            notificationService.notifyOrderShipped(order);
        }
        order.getStatusHistory().add(OrderStatusHistory.builder()
                .order(order)
                .status(newStatus)
                .note(request.getNote())
                .actorEmail(getCurrentActorEmail())
                .build());
        return OrderMapper.toDetail(orderRepository.save(order));
    }

    private OrderDetailResponse cancelOrder(Order order, String note, String actorEmail) {
        releaseOrderStock(order, "Release on cancel " + order.getOrderNumber());
        order.setStatus(OrderStatus.CANCELLED);
        order.getStatusHistory().add(OrderStatusHistory.builder()
                .order(order)
                .status(OrderStatus.CANCELLED)
                .note(note)
                .actorEmail(actorEmail)
                .build());
        return OrderMapper.toDetail(orderRepository.save(order));
    }

    private void releaseOrderStock(Order order, String note) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return;
        }
        for (OrderItem item : order.getItems()) {
            if (item.getVariant() != null) {
                inventoryService.releaseStockLocked(item.getVariant().getId(), item.getQuantity(), note);
            }
        }
    }

    private boolean isValidAdminTransition(OrderStatus current, OrderStatus next) {
        if (current == next) {
            return true;
        }
        if (current == OrderStatus.CANCELLED || current == OrderStatus.COMPLETED) {
            return false;
        }
        return switch (current) {
            case PENDING_PAYMENT -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PROCESSING || next == OrderStatus.CANCELLED;
            case PROCESSING -> next == OrderStatus.SHIPPING || next == OrderStatus.CANCELLED;
            case SHIPPING -> next == OrderStatus.DELIVERED;
            case DELIVERED -> next == OrderStatus.COMPLETED;
            default -> false;
        };
    }

    private OrderItem buildOrderItem(Order order, CartItem cartItem, ProductVariant variant, Product product) {
        String imageUrl = product.getImages().stream()
                .sorted(Comparator.comparing(ProductImage::isPrimary).reversed()
                        .thenComparing(ProductImage::getSortOrder))
                .map(ProductImage::getUrl)
                .findFirst()
                .orElse(null);
        String variantLabel = String.join(" / ",
                Arrays.stream(new String[]{variant.getColor(), variant.getSize()})
                        .filter(s -> s != null && !s.isBlank())
                        .toList());
        BigDecimal lineTotal = cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
        return OrderItem.builder()
                .order(order)
                .variant(variant)
                .productName(product.getName())
                .sku(variant.getSku())
                .variantLabel(variantLabel.isBlank() ? variant.getSku() : variantLabel)
                .imageUrl(imageUrl)
                .unitPrice(cartItem.getUnitPrice())
                .quantity(cartItem.getQuantity())
                .lineTotal(lineTotal)
                .build();
    }

    private String generateOrderNumber() {
        String date = LocalDate.now(ZoneOffset.UTC).toString().replace("-", "");
        int random = new Random().nextInt(900000) + 100000;
        return "ORD-" + date + "-" + random;
    }

    private PageResponse<OrderSummaryResponse> toSummaryPage(Page<Order> page) {
        return PageResponse.<OrderSummaryResponse>builder()
                .content(page.getContent().stream().map(OrderMapper::toSummary).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }

    private String getCurrentActorEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getEmail();
        }
        return "system";
    }
}
