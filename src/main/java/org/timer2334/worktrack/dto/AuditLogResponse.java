package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.AuditAction;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Long ticketId,
        String ticketNumber,
        Long actorId,
        String actorName,
        AuditAction action,
        String fieldName,
        String oldValue,
        String newValue,
        String details,
        Instant createdAt
) {
}
