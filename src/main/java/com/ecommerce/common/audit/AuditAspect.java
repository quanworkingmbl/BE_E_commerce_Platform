package com.ecommerce.common.audit;

import com.ecommerce.module.auth.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    @AfterReturning("@annotation(auditable)")
    public void logAdminAction(JoinPoint joinPoint, Auditable auditable) {
        Long userId = resolveCurrentUserId();
        AuditLog entry = AuditLog.builder()
                .userId(userId)
                .action(auditable.action())
                .entityType(auditable.entityType())
                .details(joinPoint.getSignature().toShortString())
                .createdAt(Instant.now())
                .build();
        auditLogRepository.save(entry);
        log.debug("Audit: {} by user {}", auditable.action(), userId);
    }

    private Long resolveCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        return null;
    }
}
