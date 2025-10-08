package com.caseStudy.invitation_service.invitation_service.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


@Configuration
public class FeignForwardHeadersConfig {

    @Bean
    public RequestInterceptor forwardActingUser() {
        return template -> {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String v = attrs.getRequest().getHeader("X-Acting-User");
            if (v != null && !v.isBlank()) {
                template.header("X-Acting-User", v);
            }
        };
    }
}
