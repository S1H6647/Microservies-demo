package com.demo.rabbitdemo.producer;

import com.demo.rabbitdemo.dto.MessagePayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbit.exchange}")
    private String exchange;

    @Value("${rabbit.routing-key}")
    private String routingKey;

    public void send(String content) {
        MessagePayload payload = MessagePayload.builder()
                .content(content)
                .sender("rabbit-demo")
                .sentAt(Instant.now())
                .build();

        // convertAndSend serializes the object to JSON (because of our
        // Jackson2JsonMessageConverter) and publishes it to the exchange.
        // The exchange then routes it to the queue via the routing key.
        rabbitTemplate.convertAndSend(exchange, routingKey, payload);

        log.info("Published message: {}", payload);
    }
}