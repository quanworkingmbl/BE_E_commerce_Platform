package com.ecommerce.module.user.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.module.auth.entity.User;
import com.ecommerce.module.auth.repository.UserRepository;
import com.ecommerce.module.auth.security.UserPrincipal;
import com.ecommerce.module.order.mapper.OrderMapper;
import com.ecommerce.module.user.dto.AddressRequest;
import com.ecommerce.module.user.dto.AddressResponse;
import com.ecommerce.module.user.entity.UserAddress;
import com.ecommerce.module.user.repository.UserAddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final UserAddressRepository addressRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AddressResponse> list() {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(getCurrentUserId())
                .stream()
                .map(OrderMapper::toAddressResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getById(Long id) {
        return OrderMapper.toAddressResponse(getOwnedAddress(id));
    }

    @Transactional
    public AddressResponse create(AddressRequest request) {
        User user = getCurrentUser();
        var existing = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(user.getId());
        boolean makeDefault = Boolean.TRUE.equals(request.getIsDefault()) || existing.isEmpty();
        if (makeDefault) {
            addressRepository.clearDefaultForUser(user.getId());
        }
        UserAddress address = UserAddress.builder()
                .user(user)
                .recipientName(request.getRecipientName())
                .phone(request.getPhone())
                .province(request.getProvince())
                .district(request.getDistrict())
                .ward(request.getWard())
                .addressLine(request.getAddressLine())
                .isDefault(makeDefault)
                .build();
        return OrderMapper.toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse update(Long id, AddressRequest request) {
        UserAddress address = getOwnedAddress(id);
        address.setRecipientName(request.getRecipientName());
        address.setPhone(request.getPhone());
        address.setProvince(request.getProvince());
        address.setDistrict(request.getDistrict());
        address.setWard(request.getWard());
        address.setAddressLine(request.getAddressLine());
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.clearDefaultForUser(address.getUser().getId());
            address.setDefault(true);
        }
        return OrderMapper.toAddressResponse(addressRepository.save(address));
    }

    @Transactional
    public void delete(Long id) {
        UserAddress address = getOwnedAddress(id);
        addressRepository.delete(address);
    }

    @Transactional
    public AddressResponse setDefault(Long id) {
        UserAddress address = getOwnedAddress(id);
        addressRepository.clearDefaultForUser(address.getUser().getId());
        address.setDefault(true);
        return OrderMapper.toAddressResponse(addressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public UserAddress getOwnedAddressEntity(Long id, Long userId) {
        return addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Address not found"));
    }

    private UserAddress getOwnedAddress(Long id) {
        return getOwnedAddressEntity(id, getCurrentUserId());
    }

    private User getCurrentUser() {
        return userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "User not found"));
    }

    private Long getCurrentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
}
