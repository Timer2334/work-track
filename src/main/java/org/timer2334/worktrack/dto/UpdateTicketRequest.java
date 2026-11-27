package org.timer2334.worktrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.timer2334.worktrack.model.enums.TicketPriority;

public record UpdateTicketRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotNull TicketPriority priority,
        @NotNull Long equipmentId,
        @NotNull Long version
) {
}
