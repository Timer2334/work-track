package org.timer2334.worktrack.dto;

import jakarta.validation.constraints.NotNull;

public record AssignTicketRequest(
        @NotNull Long engineerId,
        @NotNull Long version
) {
}
