package com.ecommerce.module.settings.service;

import com.ecommerce.module.settings.dto.SettingsResponse;
import com.ecommerce.module.settings.dto.UpdateSettingsRequest;
import com.ecommerce.module.settings.entity.SystemSetting;
import com.ecommerce.module.settings.repository.SystemSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final SystemSettingRepository systemSettingRepository;

    @Transactional(readOnly = true)
    public SettingsResponse getSettings() {
        return SettingsResponse.builder()
                .siteName(getValue("site_name", "E-Commerce Platform"))
                .supportEmail(getValue("support_email", "support@ecommerce.com"))
                .paymentExpiryMinutes(Integer.parseInt(getValue("payment_expiry_minutes", "15")))
                .lowStockDefaultThreshold(Integer.parseInt(getValue("low_stock_default_threshold", "10")))
                .build();
    }

    @Transactional
    public SettingsResponse updateSettings(UpdateSettingsRequest request) {
        save("site_name", request.getSiteName());
        save("support_email", request.getSupportEmail());
        save("payment_expiry_minutes", String.valueOf(request.getPaymentExpiryMinutes()));
        save("low_stock_default_threshold", String.valueOf(request.getLowStockDefaultThreshold()));
        return getSettings();
    }

    private String getValue(String key, String defaultValue) {
        return systemSettingRepository.findById(key)
                .map(SystemSetting::getValue)
                .orElse(defaultValue);
    }

    private void save(String key, String value) {
        systemSettingRepository.save(SystemSetting.builder().key(key).value(value).build());
    }
}
