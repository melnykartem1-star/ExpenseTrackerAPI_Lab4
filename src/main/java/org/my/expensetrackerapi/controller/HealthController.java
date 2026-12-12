package org.my.expensetrackerapi.controller;

import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.health.LiveResponse;
import org.my.expensetrackerapi.dto.health.ReadyResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;

@RestController
@RequestMapping("/healthz")
@RequiredArgsConstructor
public class HealthController {
    private final Clock clock;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/live")
    public ResponseEntity<LiveResponse> live() {
        return ResponseEntity.ok(new LiveResponse(
                "alive",
                Instant.now(clock).toString()
        ));
    }

    @GetMapping("/ready")
    public ResponseEntity<ReadyResponse> ready() {
        String timestamp = Instant.now(clock).toString();
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return ResponseEntity.ok(new ReadyResponse(
                    "ready",
                    "connected",
                    timestamp
            ));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ReadyResponse(
                    "unavailable",
                    "disconnected",
                    timestamp
            ));
        }
    }
}