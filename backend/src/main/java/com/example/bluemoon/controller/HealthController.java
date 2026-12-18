package com.example.bluemoon.controller;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Profile("docker")
public class HealthController {
    private final JdbcTemplate jdbc;
    private volatile boolean ready;

    public HealthController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @EventListener(ApplicationReadyEvent.class)
    public void markReady() { ready = true; }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        try {
            if (ready && Integer.valueOf(1).equals(jdbc.queryForObject("SELECT 1", Integer.class))) {
                return ResponseEntity.ok(Map.of("status", "UP"));
            }
        } catch (RuntimeException ignored) {
            // Return no database details or credentials from the public probe.
        }
        return ResponseEntity.status(503).body(Map.of("status", "DOWN"));
    }
}
