package com.ecommerce.module.returnrequest.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.order.entity.Order;
import com.ecommerce.module.order.entity.OrderItem;
import com.ecommerce.module.order.enums.OrderStatus;
import com.ecommerce.module.order.enums.PaymentStatus;
import com.ecommerce.module.order.repository.OrderRepository;
import com.ecommerce.module.returnrequest.dto.CreateReturnRequest;
import com.ecommerce.module.returnrequest.dto.ReturnActionRequest;
import com.ecommerce.module.returnrequest.dto.ReturnDetailResponse;
import com.ecommerce.module.returnrequest.dto.ReturnSummaryResponse;
import com.ecommerce.module.returnrequest.entity.ReturnItem;
import com.ecommerce.module.returnrequest.entity.ReturnRequest;
import com.ecommerce.module.returnrequest.enums.ReturnStatus;
import com.ecommerce.module.returnrequest.mapper.ReturnMapper;
import com.ecommerce.module.returnrequest.repository.ReturnRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReturnRequestService {

    private static final EnumSet<ReturnStatus> OPEN_STATUSES = EnumSet.of(
            ReturnStatus.REQUESTED, ReturnStatus.APPROVED, ReturnStatus.RECEIVED);

    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public ReturnDetailResponse createReturn(CreateReturnRequest request) {
        Long userId = getCurrentUserId();
        Order order = orderRepository.findByIdAndUserId(request.getOrderId(), userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Order not found"));

        if (order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.RETURN_NOT_ELIGIBLE, "Chỉ trả hàng được khi đơn đã giao");
        }
        if (returnRequestRepository.existsByOrderIdAndStatusIn(order.getId(), OPEN_STATUSES)) {
            throw new BusinessException(ErrorCode.CONFLICT, "Đơn hàng đã có yêu cầu trả hàng đang xử lý");
        }

        Map<Long, OrderItem> itemMap = order.getItems().stream()
                .collect(Collectors.toMap(OrderItem::getId, Function.identity()));

        ReturnRequest returnRequest = ReturnRequest.builder()
                .order(order)
                .user(order.getUser())
                .status(ReturnStatus.REQUESTED)
                .reason(request.getReason())
                .build();

        for (CreateReturnRequest.ReturnItemRequest itemReq : request.getItems()) {
            OrderItem orderItem = itemMap.get(itemReq.getOrderItemId());
            if (orderItem == null) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Order item không thuộc đơn hàng");
            }
            if (itemReq.getQuantity() <= 0 || itemReq.getQuantity() > orderItem.getQuantity()) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Số lượng trả không hợp lệ");
            }
            returnRequest.getItems().add(ReturnItem.builder()
                    .returnRequest(returnRequest)
                    .orderItem(orderItem)
                    .quantity(itemReq.getQuantity())
                    .itemReason(itemReq.getItemReason())
                    .build());
        }

        ReturnRequest saved = returnRequestRepository.save(returnRequest);
        return ReturnMapper.toDetail(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReturnSummaryResponse> listUserReturns(Pageable pageable) {
        Page<ReturnRequest> page = returnRequestRepository.findByUserIdOrderByCreatedAtDesc(getCurrentUserId(), pageable);
        return toSummaryPage(page);
    }

    @Transactional
    public ReturnDetailResponse cancelReturn(Long id) {
        ReturnRequest request = returnRequestRepository.findByIdAndUserId(id, getCurrentUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Return request not found"));
        if (request.getStatus() != ReturnStatus.REQUESTED) {
            throw new BusinessException(ErrorCode.INVALID_RETURN_STATUS, "Chỉ hủy được yêu cầu đang chờ duyệt");
        }
        request.setStatus(ReturnStatus.CANCELLED);
        return ReturnMapper.toDetail(returnRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReturnSummaryResponse> listAdmin(ReturnStatus status, String search, Pageable pageable) {
        Page<ReturnRequest> page = returnRequestRepository.searchAdmin(status, search, pageable);
        return toSummaryPage(page);
    }

    @Transactional(readOnly = true)
    public ReturnDetailResponse getAdminReturn(Long id) {
        ReturnRequest request = returnRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Return request not found"));
        return ReturnMapper.toDetail(request);
    }

    @Transactional
    public ReturnDetailResponse approve(Long id, ReturnActionRequest body) {
        ReturnRequest request = getForAdminAction(id, ReturnStatus.REQUESTED);
        request.setStatus(ReturnStatus.APPROVED);
        request.setAdminNote(body != null ? body.getNote() : null);
        return ReturnMapper.toDetail(returnRequestRepository.save(request));
    }

    @Transactional
    public ReturnDetailResponse reject(Long id, ReturnActionRequest body) {
        ReturnRequest request = getForAdminAction(id, ReturnStatus.REQUESTED);
        request.setStatus(ReturnStatus.REJECTED);
        request.setAdminNote(body != null ? body.getNote() : null);
        return ReturnMapper.toDetail(returnRequestRepository.save(request));
    }

    @Transactional
    public ReturnDetailResponse markReceived(Long id) {
        ReturnRequest request = getForAdminAction(id, ReturnStatus.APPROVED);
        request.setStatus(ReturnStatus.RECEIVED);
        return ReturnMapper.toDetail(returnRequestRepository.save(request));
    }

    @Transactional
    public ReturnDetailResponse markRefunded(Long id) {
        ReturnRequest request = getForAdminAction(id, ReturnStatus.RECEIVED);
        request.setStatus(ReturnStatus.REFUNDED);
        if (request.getRefundAmount() == null) {
            BigDecimal amount = request.getItems().stream()
                    .map(i -> i.getOrderItem().getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            request.setRefundAmount(amount);
        }
        Order order = request.getOrder();
        order.setPaymentStatus(PaymentStatus.REFUNDED);
        return ReturnMapper.toDetail(returnRequestRepository.save(request));
    }

    private ReturnRequest getForAdminAction(Long id, ReturnStatus expected) {
        ReturnRequest request = returnRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Return request not found"));
        if (request.getStatus() != expected) {
            throw new BusinessException(ErrorCode.INVALID_RETURN_STATUS,
                    "Expected status " + expected + " but was " + request.getStatus());
        }
        return request;
    }

    private PageResponse<ReturnSummaryResponse> toSummaryPage(Page<ReturnRequest> page) {
        return PageResponse.<ReturnSummaryResponse>builder()
                .content(page.getContent().stream().map(ReturnMapper::toSummary).toList())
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
}
