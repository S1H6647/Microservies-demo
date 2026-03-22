package com.demo.servicea.controller;

import com.demo.servicea.publisher.EventPublisher;
import com.demo.servicea.service.ServiceBClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CallController {

    private final ServiceBClientService service;
    private final EventPublisher eventPublisher;

    @GetMapping("/call")
    public ResponseEntity<Map<String, String>> call(
            @RequestHeader(value = "X-User-Name", required = false)
            String userId
    ) {
        log.info("Request received from userId={}", userId);

        // 1. SYNC — call service-b and wait for response
        var response = new HashMap<>(service.callHello());
        response.put("calledBy", userId != null ? userId : "unknown");

        // 2. ASYNC — publish event to RabbitMQ, don't wait
        // This happens after the sync call but before returning to the client.
        // The client gets the response immediately — it never waits for
        // service-b to consume the event.
        eventPublisher.publishCallEvent(userId);

        return ResponseEntity.ok(response);
    }
}

