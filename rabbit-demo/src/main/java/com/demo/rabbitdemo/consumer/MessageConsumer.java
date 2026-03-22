package com.demo.rabbitdemo.consumer;

import com.demo.rabbitdemo.dto.MessagePayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MessageConsumer {

    // queues = the queue name to listen on.
    // Spring AMQP deserializes the JSON back into MessagePayload
    // using the same Jackson2JsonMessageConverter.
    @RabbitListener(queues = "${rabbit.queue}")
    public void consume(MessagePayload payload) {
        log.info("Consumed message: content='{}', sender='{}', sentAt='{}'",
                payload.content(),
                payload.sender(),
                payload.sentAt());
    }
}
