package com.example.task_checklist.config;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class E2ETimeConfig {

    private static final ZoneId TOKYO_ZONE = ZoneId.of("Asia/Tokyo");

    @Bean
    @Primary
    public Clock e2eClock() {
        return Clock.fixed(
            Instant.parse("2026-11-01T09:00:00+09:00"),
            TOKYO_ZONE
        );
    }
}