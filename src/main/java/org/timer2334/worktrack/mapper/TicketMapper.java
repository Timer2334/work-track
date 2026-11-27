package org.timer2334.worktrack.mapper;

import org.springframework.stereotype.Component;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.dto.CommentResponse;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.entity.TicketAuditLog;
import org.timer2334.worktrack.model.entity.TicketComment;

@Component
public class TicketMapper {

    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getTicketNumber(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getEquipment().getId(),
                ticket.getEquipment().getInventoryNumber(),
                ticket.getEquipment().getName(),
                ticket.getReporter().getId(),
                ticket.getReporter().getFullName(),
                ticket.getAssignee() != null ? ticket.getAssignee().getId() : null,
                ticket.getAssignee() != null ? ticket.getAssignee().getFullName() : null,
                ticket.getResolutionSummary(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getResolvedAt(),
                ticket.getClosedAt(),
                ticket.getVersion()
        );
    }

    public CommentResponse toCommentResponse(TicketComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTicket().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getFullName(),
                comment.getAuthor().getRole(),
                comment.getBody(),
                comment.isInternalNote(),
                comment.getCreatedAt()
        );
    }

    public AuditLogResponse toAuditLogResponse(TicketAuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getTicket().getId(),
                log.getTicket().getTicketNumber(),
                log.getActor().getId(),
                log.getActor().getFullName(),
                log.getAction(),
                log.getFieldName(),
                log.getOldValue(),
                log.getNewValue(),
                log.getDetails(),
                log.getCreatedAt()
        );
    }
}
