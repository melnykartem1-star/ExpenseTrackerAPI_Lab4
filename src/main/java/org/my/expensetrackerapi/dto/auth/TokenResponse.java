package org.my.expensetrackerapi.dto.auth;

public record TokenResponse(
        String accessToken,
        String tokenType
) {}
