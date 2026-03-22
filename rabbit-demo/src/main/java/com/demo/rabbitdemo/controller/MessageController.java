package com.demo.rabbitdemo.controller;

import com.demo.rabbitdemo.producer.MessageProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageProducer producer;

    @PostMapping("/publish")
    public ResponseEntity<Map<String, String>> publish(
            @RequestParam String content
    ) {
        producer.send(content);
        return ResponseEntity.ok(Map.of(
                "status", "published",
                "content", content
        ));
    }
}
