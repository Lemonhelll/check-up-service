package com.checkupservice.config.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<SessionAuthenticationFilter> sessionAuthFilterRegistration(
        SessionAuthenticationFilter filter
    ) {
        FilterRegistrationBean<SessionAuthenticationFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/api/v1/users/*", "/api/v1/users/*/*", "/api/v1/users/*/*/*");
        registration.setOrder(1);
        return registration;
    }
}
