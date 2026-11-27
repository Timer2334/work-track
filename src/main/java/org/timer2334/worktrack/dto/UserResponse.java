package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String email,
        String department,
        Role role,
        boolean enabled,
        Instant createdAt,
        Long version
) {
}
