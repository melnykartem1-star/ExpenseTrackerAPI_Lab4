package org.my.expensetrackerapi.dto.health;

public record ReadyResponse(
        String status,
        String database,
        String timestamp
) {}