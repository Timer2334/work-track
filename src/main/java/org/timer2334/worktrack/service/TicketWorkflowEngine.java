package org.timer2334.worktrack.service;

import org.springframework.stereotype.Component;
import org.timer2334.worktrack.exception.BusinessRuleException;
import org.timer2334.worktrack.exception.ForbiddenOperationException;
import org.timer2334.worktrack.exception.InvalidStatusTransitionException;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.model.enums.TicketStatus;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class TicketWorkflowEngine {

    private static final Map<TicketStatus, List<TicketStatus>> TRANSITIONS = new EnumMap<>(TicketStatus.class);

    static {
        TRANSITIONS.put(TicketStatus.NEW, List.of(TicketStatus.ASSIGNED));
        TRANSITIONS.put(TicketStatus.ASSIGNED, List.of(TicketStatus.IN_PROGRESS));
        TRANSITIONS.put(TicketStatus.IN_PROGRESS, List.of(TicketStatus.WAITING_FOR_PARTS, TicketStatus.RESOLVED));
        TRANSITIONS.put(TicketStatus.WAITING_FOR_PARTS, List.of(TicketStatus.IN_PROGRESS));
        TRANSITIONS.put(TicketStatus.RESOLVED, List.of(TicketStatus.CLOSED, TicketStatus.IN_PROGRESS));
        TRANSITIONS.put(TicketStatus.CLOSED, List.of());
    }

    public List<TicketStatus> getAllowedTransitions(Ticket ticket, User actor) {
        List<TicketStatus> candidates = TRANSITIONS.getOrDefault(ticket.getStatus(), List.of());
        return candidates.stream()
                .filter(target -> isActorPermitted(ticket, target, actor))
                .filter(target -> target != TicketStatus.ASSIGNED || ticket.getAssignee() != null)
                .toList();
    }

    public void validateTransition(Ticket ticket, TicketStatus targetStatus, User actor) {
        TicketStatus currentStatus = ticket.getStatus();
        List<TicketStatus> candidates = TRANSITIONS.getOrDefault(currentStatus, List.of());
        if (!candidates.contains(targetStatus)) {
            throw new InvalidStatusTransitionException(
                    "Invalid status transition from " + currentStatus + " to " + targetStatus
            );
        }
        if (targetStatus == TicketStatus.ASSIGNED && ticket.getAssignee() == null) {
            throw new BusinessRuleException("Cannot move ticket to ASSIGNED without an assigned engineer");
        }
        if (!isActorPermitted(ticket, targetStatus, actor)) {
            throw new ForbiddenOperationException(
                    "Role " + actor.getRole() + " is not permitted to transition ticket to " + targetStatus
            );
        }
    }

    private boolean isActorPermitted(Ticket ticket, TicketStatus targetStatus, User actor) {
        Role role = actor.getRole();
        if (role == Role.ADMIN || role == Role.MANAGER) {
            return true;
        }
        boolean isReporter = ticket.getReporter() != null && Objects.equals(ticket.getReporter().getId(), actor.getId());
        boolean isAssignee = ticket.getAssignee() != null && Objects.equals(ticket.getAssignee().getId(), actor.getId());

        return switch (targetStatus) {
            case IN_PROGRESS -> {
                if (ticket.getStatus() == TicketStatus.RESOLVED) {
                    yield isReporter || (role == Role.ENGINEER && isAssignee);
                }
                yield role == Role.ENGINEER && isAssignee;
            }
            case WAITING_FOR_PARTS, RESOLVED -> role == Role.ENGINEER && isAssignee;
            case CLOSED -> isReporter;
            case ASSIGNED, NEW -> false;
        };
    }
}
