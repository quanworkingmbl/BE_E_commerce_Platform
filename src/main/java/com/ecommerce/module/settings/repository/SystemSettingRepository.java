package com.ecommerce.module.settings.repository;

import com.ecommerce.module.settings.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, String> {
}
