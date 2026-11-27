package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.TicketStatus;

import java.util.List;

public record TicketDetailResponse(
        TicketResponse ticket,
        List<TicketStatus> allowedTransitions,
        List<CommentResponse> comments,
        List<AuditLogResponse> auditLogs
) {
}
