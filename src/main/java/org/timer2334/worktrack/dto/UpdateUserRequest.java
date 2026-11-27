package org.timer2334.worktrack.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.timer2334.worktrack.model.enums.Role;

public record UpdateUserRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 100) String department,
        @NotNull Role role,
        boolean enabled,
        @Size(min = 6, max = 100) String newPassword,
        Long version
) {
}
