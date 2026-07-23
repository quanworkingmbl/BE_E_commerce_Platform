package com.ecommerce.module.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MailService {

    public void sendOrderShippedEmail(String toEmail, String orderNumber) {
        log.info("[EMAIL STUB] Order shipped email to {} for order {}", toEmail, orderNumber);
    }
}
