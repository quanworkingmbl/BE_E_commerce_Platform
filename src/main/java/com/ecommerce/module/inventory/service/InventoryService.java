package com.ecommerce.module.inventory.service;

import com.ecommerce.common.dto.PageResponse;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.repository.UserRepository;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.catalog.entity.ProductVariant;
import com.ecommerce.module.catalog.repository.ProductVariantRepository;
import com.ecommerce.module.inventory.dto.*;
import com.ecommerce.module.inventory.entity.InventoryLog;
import com.ecommerce.module.inventory.enums.InventoryLogType;
import com.ecommerce.module.inventory.mapper.InventoryMapper;
import com.ecommerce.module.inventory.repository.InventoryLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductVariantRepository variantRepository;
    private final InventoryLogRepository logRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<InventoryItemResponse> list(Pageable pageable, String search, Boolean lowStockOnly) {
        List<ProductVariant> variants = variantRepository.findAll().stream()
                .filter(v -> v.isActive())
                .filter(v -> search == null || search.isBlank()
                        || v.getSku().toLowerCase().contains(search.toLowerCase())
                        || v.getProduct().getName().toLowerCase().contains(search.toLowerCase()))
                .filter(v -> lowStockOnly == null || !lowStockOnly
                        || v.getStockQuantity() <= v.getLowStockThreshold())
                .sorted(Comparator.comparing(ProductVariant::getId))
                .toList();

        int start = (int) pageable.getOffset();
        List<InventoryItemResponse> pageContent;
        if (start >= variants.size()) {
            pageContent = List.of();
        } else {
            int end = Math.min(start + pageable.getPageSize(), variants.size());
            pageContent = variants.subList(start, end).stream()
                    .map(InventoryMapper::toItemResponse)
                    .toList();
        }

        int totalPages = pageable.getPageSize() == 0 ? 0
                : (int) Math.ceil((double) variants.size() / pageable.getPageSize());

        return PageResponse.<InventoryItemResponse>builder()
                .content(pageContent)
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalElements(variants.size())
                .totalPages(totalPages)
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryLogResponse> getLogs(Long variantId, Pageable pageable) {
        getVariant(variantId);
        Page<InventoryLog> page = logRepository.findByVariantIdOrderByCreatedAtDesc(variantId, pageable);
        return PageResponse.<InventoryLogResponse>builder()
                .content(page.getContent().stream().map(InventoryMapper::toLogResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Transactional
    public InventoryItemResponse stockIn(Long variantId, StockInRequest request) {
        ProductVariant variant = getVariant(variantId);
        int before = variant.getStockQuantity();
        int after = before + request.getQuantity();
        variant.setStockQuantity(after);
        variantRepository.save(variant);

        InventoryLog log = InventoryLog.builder()
                .variant(variant)
                .logType(InventoryLogType.IN)
                .quantity(request.getQuantity())
                .stockBefore(before)
                .stockAfter(after)
                .note(request.getNote())
                .createdBy(getCurrentUser())
                .build();
        logRepository.save(log);

        return InventoryMapper.toItemResponse(variant);
    }

    @Transactional
    public InventoryItemResponse updateThreshold(Long variantId, ThresholdUpdateRequest request) {
        ProductVariant variant = getVariant(variantId);
        variant.setLowStockThreshold(request.getLowStockThreshold());
        return InventoryMapper.toItemResponse(variantRepository.save(variant));
    }

    @Transactional
    public void adjustStock(Long variantId, InventoryLogType type, int quantity, String note) {
        ProductVariant variant = getVariant(variantId);
        applyStockChange(variant, type, quantity, note, null);
    }

    @Transactional
    public void reserveStockLocked(Long variantId, int quantity, String note) {
        ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Variant not found"));
        applyStockChange(variant, InventoryLogType.RESERVE, quantity, note, null);
    }

    @Transactional
    public void releaseStockLocked(Long variantId, int quantity, String note) {
        ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Variant not found"));
        applyStockChange(variant, InventoryLogType.RELEASE, quantity, note, null);
    }

    private void applyStockChange(ProductVariant variant, InventoryLogType type, int quantity, String note, User actor) {
        int before = variant.getStockQuantity();
        int after = switch (type) {
            case IN, RELEASE -> before + quantity;
            case OUT, RESERVE -> before - quantity;
        };
        if (after < 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK,
                    "Insufficient stock for variant " + variant.getSku());
        }
        variant.setStockQuantity(after);
        variantRepository.save(variant);

        InventoryLog log = InventoryLog.builder()
                .variant(variant)
                .logType(type)
                .quantity(quantity)
                .stockBefore(before)
                .stockAfter(after)
                .note(note)
                .createdBy(actor)
                .build();
        logRepository.save(log);
    }

    @Transactional
    public ProductVariant getVariantForUpdate(Long variantId) {
        return variantRepository.findByIdForUpdate(variantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Variant not found"));
    }

    private ProductVariant getVariant(Long variantId) {
        return variantRepository.findById(variantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Variant not found"));
    }

    private User getCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return userRepository.findById(principal.getId()).orElse(null);
        }
        return null;
    }
}
