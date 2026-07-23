package com.ecommerce.module.notification.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.notification.dto.NotificationResponse;
import com.ecommerce.module.notification.dto.UnreadCountResponse;
import com.ecommerce.module.notification.entity.Notification;
import com.ecommerce.module.notification.enums.NotificationCategory;
import com.ecommerce.module.notification.mapper.NotificationMapper;
import com.ecommerce.module.notification.repository.NotificationRepository;
import com.ecommerce.module.order.entity.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final MailService mailService;

    @Transactional
    public Notification create(
            User user,
            String title,
            String message,
            NotificationCategory category,
            String referenceType,
            Long referenceId,
            String actionUrl) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .category(category)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .actionUrl(actionUrl)
                .read(false)
                .build();
        return notificationRepository.save(notification);
    }

    @Transactional
    public void notifyOrderShipped(Order order) {
        String title = "Đơn hàng đang được giao";
        String message = "Đơn hàng " + order.getOrderNumber() + " đã được giao cho đơn vị vận chuyển.";
        create(order.getUser(), title, message, NotificationCategory.ORDER, "ORDER", order.getId(), null);
        mailService.sendOrderShippedEmail(order.getUser().getEmail(), order.getOrderNumber());
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(Pageable pageable, NotificationCategory category, Boolean read) {
        Long userId = getCurrentUserId();
        Page<Notification> page = notificationRepository.searchByUser(userId, category, read, pageable);
        return PageResponse.<NotificationResponse>builder()
                .content(page.getContent().stream().map(NotificationMapper::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse unreadCount() {
        long count = notificationRepository.countByUserIdAndReadFalse(getCurrentUserId());
        return UnreadCountResponse.builder().unreadCount(count).build();
    }

    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_NOT_FOUND));
        if (!notification.getUser().getId().equals(getCurrentUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        notification.setRead(true);
        return NotificationMapper.toResponse(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllRead() {
        notificationRepository.markAllRead(getCurrentUserId());
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
}
