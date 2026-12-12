package org.my.expensetrackerapi.dto.user;

import jakarta.validation.constraints.NotNull;
import org.my.expensetrackerapi.entity.Role;

public record RoleUpdateRequest(
        @NotNull(message = "role is required")
        Role role
) {}
