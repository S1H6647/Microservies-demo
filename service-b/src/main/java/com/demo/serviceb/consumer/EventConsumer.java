package com.demo.serviceb.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class EventConsumer {

    // Listens on events.queue.
    // Spring deserializes the JSON back into a Map automatically
    // using the Jackson2JsonMessageConverter declared in RabbitMQConfig.
    // This runs on a separate RabbitMQ listener thread —
    // completely independent of the HTTP thread that published the event.
    @RabbitListener(queues = "${rabbit.queue}")
    public void consume(Map<String, String> event) {
        log.info("Received event: type={}, userId={}, timestamp={}",
                event.get("type"),
                event.get("userId"),
                event.get("timestamp"));

        // In the healthcare project this is where real work happens:
        // update a record, trigger a notification, bill a patient, etc.
    }
}