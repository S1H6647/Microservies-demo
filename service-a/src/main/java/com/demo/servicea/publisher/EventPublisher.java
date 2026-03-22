package com.demo.servicea.publisher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbit.exchange}")
    private String exchange;

    @Value("${rabbit.routing-key}")
    private String routingKey;

    public void publishCallEvent(String userId) {
        Map<String, String> event = Map.of(
                "type", "CALL_EXECUTED",
                "userId", userId != null ? userId : "unknown",
                "timestamp", Instant.now().toString()
        );

        rabbitTemplate.convertAndSend(exchange, routingKey, event);

        log.info("Published CALL_EXECUTED event for userId={}", userId);
    }
}
