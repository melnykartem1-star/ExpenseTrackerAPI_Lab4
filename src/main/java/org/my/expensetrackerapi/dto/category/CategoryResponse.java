package org.my.expensetrackerapi.dto.category;

public record CategoryResponse(
        Long id,
        String name,
        Long userId
) {}