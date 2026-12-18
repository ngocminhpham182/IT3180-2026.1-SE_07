package com.example.bluemoon.config;

import com.example.bluemoon.controller.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DockerHealthTest {
    @Test void waitsForStartupThenChecksDatabaseAndHidesFailureDetails() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        HealthController health = new HealthController(jdbc);
        assertEquals(503, health.health().getStatusCode().value());
        verifyNoInteractions(jdbc);
        health.markReady();
        when(jdbc.queryForObject("SELECT 1", Integer.class)).thenReturn(1);
        assertEquals(200, health.health().getStatusCode().value());
        when(jdbc.queryForObject("SELECT 1", Integer.class)).thenThrow(new RuntimeException("private database details"));
        var response = health.health();
        assertEquals(503, response.getStatusCode().value());
        assertEquals(java.util.Map.of("status", "DOWN"), response.getBody());
    }
}
