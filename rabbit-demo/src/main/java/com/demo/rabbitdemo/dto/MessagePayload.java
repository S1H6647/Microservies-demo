package com.demo.rabbitdemo.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record MessagePayload(
        String content,
        String sender,
        Instant sentAt
) {
}
