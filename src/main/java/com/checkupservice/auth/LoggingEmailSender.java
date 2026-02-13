package com.checkupservice.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@ConditionalOnMissingBean(EmailSender.class)
public class LoggingEmailSender implements EmailSender {

    @Override
    public void send(String email, String subject, String body) {
        log.info("EMAIL OTP to={} subject={} body={}", email, subject, body);
    }
}

