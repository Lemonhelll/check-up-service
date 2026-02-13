package com.checkupservice.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@ConditionalOnMissingBean(SmsSender.class)
public class LoggingSmsSender implements SmsSender {

    @Override
    public void send(String phone, String message) {
        log.info("SMS OTP phone={} message={}", phone, message);
    }
}
