package org.my.expensetrackerapi.dto.user;

import org.my.expensetrackerapi.entity.Role;

public record UserResponse(
        Long id,
        String name,
        String username,
        Role role
) {}