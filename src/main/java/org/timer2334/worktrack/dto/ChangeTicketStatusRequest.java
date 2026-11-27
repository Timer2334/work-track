package org.timer2334.worktrack.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.timer2334.worktrack.model.enums.TicketStatus;

public record ChangeTicketStatusRequest(
        @NotNull TicketStatus targetStatus,
        @Size(max = 2000) String comment,
        @NotNull Long version
) {
}
