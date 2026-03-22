package com.demo.servicea.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceBClientService {

    private final WebClient serviceBWebClient;

    @CircuitBreaker(name = "service-b", fallbackMethod = "fallback")
    public Map<String, String> callHello() {
        log.info("Calling service-b /hello");

        Map response = serviceBWebClient
                .get()
                .uri("/hello")
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        log.info("Response from service-b {}", response);
        return response;
    }

    private Map<String, String> fallback(Throwable t) {
        log.warn("Circuit breaker fired for service-b. Reason: {}", t.getMessage());

        return Map.of(
                "service", "service-a",
                "status", "fallback",
                "message", "service-b is unavailable, please try again later"
        );
    }

}

