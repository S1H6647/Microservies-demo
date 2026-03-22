package com.demo.servicea.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${services.service-b.url}")
    private String serviceBUrl;

    @Bean
    public WebClient serviceBWebClient() {
        return WebClient.builder()
                .baseUrl(serviceBUrl)
                .build();
    }
}

