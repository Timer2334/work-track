package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String ticketNumber,
        String title,
        String description,
        TicketPriority priority,
        TicketStatus status,
        Long equipmentId,
        String equipmentInventoryNumber,
        String equipmentName,
        Long reporterId,
        String reporterName,
        Long assigneeId,
        String assigneeName,
        String resolutionSummary,
        Instant createdAt,
        Instant updatedAt,
        Instant resolvedAt,
        Instant closedAt,
        Long version
) {
}
