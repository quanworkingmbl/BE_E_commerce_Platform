package com.ecommerce.module.payment.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.order.entity.Order;
import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.enums.PaymentStatus;
import com.ecommerce.module.order.repository.OrderRepository;
import com.ecommerce.module.order.entity.OrderStatusHistory;
import com.ecommerce.module.payment.dto.CreatePaymentResponse;
import com.ecommerce.module.payment.dto.PaymentStatusResponse;
import com.ecommerce.module.payment.dto.PaymentSummaryResponse;
import com.ecommerce.module.payment.entity.Payment;
import com.ecommerce.module.payment.entity.PaymentWebhookEvent;
import com.ecommerce.module.payment.enums.PaymentProvider;
import com.ecommerce.module.payment.enums.PaymentTransactionStatus;
import com.ecommerce.module.payment.mapper.PaymentMapper;
import com.ecommerce.module.payment.repository.PaymentRepository;
import com.ecommerce.module.payment.repository.PaymentWebhookEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentWebhookEventRepository webhookEventRepository;
    private final OrderRepository orderRepository;
    private final VnpayClient vnpayClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public CreatePaymentResponse createPayment(Long orderId, String clientIp) {
        Long userId = getCurrentUserId();
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Đơn hàng không ở trạng thái chờ thanh toán");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Đơn hàng đã thanh toán");
        }

        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        if (payment == null) {
            String txnRef = order.getOrderNumber() + "-" + UUID.randomUUID().toString().substring(0, 8);
            payment = Payment.builder()
                    .order(order)
                    .amount(order.getTotalAmount())
                    .provider(PaymentProvider.VNPAY)
                    .status(PaymentTransactionStatus.PENDING)
                    .txnRef(txnRef)
                    .build();
            payment = paymentRepository.save(payment);
        } else if (payment.getStatus() == PaymentTransactionStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Đơn hàng đã thanh toán");
        }

        String orderInfo = "Thanh toan don hang " + order.getOrderNumber();
        String paymentUrl = vnpayClient.buildPaymentUrl(
                payment.getTxnRef(),
                payment.getAmount(),
                orderInfo,
                clientIp);

        return CreatePaymentResponse.builder()
                .paymentId(payment.getId())
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .txnRef(payment.getTxnRef())
                .paymentUrl(paymentUrl)
                .status(payment.getStatus().name())
                .build();
    }

    @Transactional(readOnly = true)
    public PaymentStatusResponse getPaymentStatus(Long orderId) {
        Long userId = getCurrentUserId();
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));

        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return PaymentStatusResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .orderStatus(order.getStatus().name())
                .paymentStatus(order.getPaymentStatus().name())
                .transactionStatus(payment != null ? payment.getStatus().name() : null)
                .txnRef(payment != null ? payment.getTxnRef() : null)
                .paid(order.getPaymentStatus() == PaymentStatus.PAID)
                .build();
    }

    @Transactional
    public String handleVnpayReturn(Map<String, String> params) {
        VnpayProcessResult result = processVnpayCallback(params, "RETURN");
        if (result.success()) {
            return buildReturnHtml(true, result.orderNumber());
        }
        return buildReturnHtml(false, result.orderNumber());
    }

    @Transactional
    public String handleVnpayIpn(Map<String, String> params) {
        VnpayProcessResult result = processVnpayCallback(params, "IPN");
        if (result.alreadyProcessed()) {
            return "00";
        }
        return result.success() ? "00" : "01";
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentSummaryResponse> listAdminPayments(
            Pageable pageable,
            PaymentTransactionStatus status,
            String search,
            Instant from,
            Instant to) {
        Page<Payment> page = paymentRepository.searchAdmin(status, search, from, to, pageable);
        return PageResponse.<PaymentSummaryResponse>builder()
                .content(page.getContent().stream().map(PaymentMapper::toSummary).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private VnpayProcessResult processVnpayCallback(Map<String, String> params, String source) {
        if (!vnpayClient.verifyReturnParams(params)) {
            log.warn("VNPay {} invalid signature: {}", source, params.get("vnp_TxnRef"));
            return new VnpayProcessResult(false, null, false);
        }

        String txnRef = params.get("vnp_TxnRef");
        String transactionNo = params.get("vnp_TransactionNo");
        String responseCode = params.get("vnp_ResponseCode");
        String bankCode = params.get("vnp_BankCode");

        String idempotencyKey = "VNPAY:" + txnRef + ":" + transactionNo + ":" + responseCode;
        PaymentWebhookEvent existing = webhookEventRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null && existing.isProcessed()) {
            Payment payment = paymentRepository.findByTxnRef(txnRef).orElse(null);
            String orderNumber = payment != null ? payment.getOrder().getOrderNumber() : null;
            return new VnpayProcessResult(vnpayClient.isSuccessResponse(responseCode), orderNumber, true);
        }

        PaymentWebhookEvent event = existing != null ? existing : PaymentWebhookEvent.builder()
                .idempotencyKey(idempotencyKey)
                .provider(PaymentProvider.VNPAY)
                .payload(toJson(params))
                .processed(false)
                .build();

        Payment payment = paymentRepository.findByTxnRef(txnRef)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Payment not found"));

        Order order = payment.getOrder();
        String orderNumber = order.getOrderNumber();

        if (payment.getStatus() == PaymentTransactionStatus.COMPLETED) {
            event.setProcessed(true);
            webhookEventRepository.save(event);
            return new VnpayProcessResult(true, orderNumber, true);
        }

        payment.setGatewayTransactionNo(transactionNo);
        payment.setGatewayResponseCode(responseCode);
        payment.setGatewayBankCode(bankCode);

        if (vnpayClient.isSuccessResponse(responseCode)) {
            markOrderPaid(order, payment);
            event.setProcessed(true);
            webhookEventRepository.save(event);
            paymentRepository.save(payment);
            log.info("VNPay {} success for order {}", source, orderNumber);
            return new VnpayProcessResult(true, orderNumber, false);
        }

        payment.setStatus(PaymentTransactionStatus.FAILED);
        event.setProcessed(true);
        webhookEventRepository.save(event);
        paymentRepository.save(payment);
        log.info("VNPay {} failed for order {} code={}", source, orderNumber, responseCode);
        return new VnpayProcessResult(false, orderNumber, false);
    }

    private void markOrderPaid(Order order, Payment payment) {
        if (order.getStatus() == OrderStatus.CONFIRMED && order.getPaymentStatus() == PaymentStatus.PAID) {
            payment.setStatus(PaymentTransactionStatus.COMPLETED);
            payment.setPaidAt(Instant.now());
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            return;
        }
        payment.setStatus(PaymentTransactionStatus.COMPLETED);
        payment.setPaidAt(Instant.now());
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setStatus(OrderStatus.CONFIRMED);
        order.getStatusHistory().add(OrderStatusHistory.builder()
                .order(order)
                .status(OrderStatus.CONFIRMED)
                .note("Thanh toán VNPay thành công")
                .actorEmail("system")
                .build());
        orderRepository.save(order);
    }

    private String toJson(Map<String, String> params) {
        try {
            return objectMapper.writeValueAsString(params);
        } catch (JsonProcessingException e) {
            return params.toString();
        }
    }

    private String buildReturnHtml(boolean success, String orderNumber) {
        String title = success ? "Thanh toán thành công" : "Thanh toán thất bại";
        String message = success
                ? "Đơn hàng " + (orderNumber != null ? orderNumber : "") + " đã được xác nhận."
                : "Giao dịch không thành công. Vui lòng thử lại.";
        return """
                <!DOCTYPE html>
                <html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
                <title>%s</title></head>
                <body style="font-family:sans-serif;text-align:center;padding:2rem;">
                <h2>%s</h2><p>%s</p>
                <p style="color:#888;font-size:0.9rem;">Bạn có thể đóng cửa sổ này.</p>
                </body></html>
                """.formatted(title, title, message);
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }

    private record VnpayProcessResult(boolean success, String orderNumber, boolean alreadyProcessed) {
    }
}
