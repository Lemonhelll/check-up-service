package com.checkupservice.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
@ConditionalOnProperty(name = "app.sms.provider", havingValue = "smsru")
public class SmsRuSmsSender implements SmsSender {

    private final RestClient restClient = RestClient.create();

    @Value("${app.sms.smsru.endpoint:https://sms.ru/sms/send}")
    private String endpoint;

    @Value("${app.sms.smsru.api-key:}")
    private String apiKey;

    @Value("${app.sms.smsru.from:}")
    private String senderName;

    @Override
    public void send(String phone, String message) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("SMS provider api key is not configured");
        }

        String responseBody = restClient.post()
            .uri(endpoint)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(buildForm(phone, message))
            .retrieve()
            .body(String.class);

        if (responseBody == null || !responseBody.contains("\"status\":\"OK\"")) {
            log.error("SMS.RU returned non-OK response for phone={} body={}", phone, responseBody);
            throw new IllegalStateException("Failed to send OTP SMS");
        }

        log.info("SMS.RU OTP sent successfully for phone={}", phone);
    }

    private String buildForm(String phone, String message) {
        StringBuilder builder = new StringBuilder();
        builder.append("api_id=").append(encode(apiKey));
        builder.append("&to=").append(encode(phone));
        builder.append("&msg=").append(encode(message));
        builder.append("&json=1");
        if (StringUtils.hasText(senderName)) {
            builder.append("&from=").append(encode(senderName));
        }
        return builder.toString();
    }

    private String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }
}

