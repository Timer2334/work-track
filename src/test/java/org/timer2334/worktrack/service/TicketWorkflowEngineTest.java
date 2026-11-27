package org.timer2334.worktrack.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.timer2334.worktrack.exception.BusinessRuleException;
import org.timer2334.worktrack.exception.ForbiddenOperationException;
import org.timer2334.worktrack.exception.InvalidStatusTransitionException;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.model.enums.TicketStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketWorkflowEngineTest {

    private TicketWorkflowEngine engine;
    private User employee;
    private User engineer;
    private User manager;
    private User admin;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        engine = new TicketWorkflowEngine();

        employee = new User();
        employee.setId(1L);
        employee.setRole(Role.EMPLOYEE);

        engineer = new User();
        engineer.setId(2L);
        engineer.setRole(Role.ENGINEER);

        manager = new User();
        manager.setId(3L);
        manager.setRole(Role.MANAGER);

        admin = new User();
        admin.setId(4L);
        admin.setRole(Role.ADMIN);

        ticket = new Ticket();
        ticket.setId(10L);
        ticket.setStatus(TicketStatus.NEW);
        ticket.setReporter(employee);
        ticket.setAssignee(engineer);
    }

    @Test
    @DisplayName("Allowed transitions from NEW when assignee is set")
    void testNewToAssignedAllowed() {
        List<TicketStatus> allowed = engine.getAllowedTransitions(ticket, manager);
        assertTrue(allowed.contains(TicketStatus.ASSIGNED));
    }

    @Test
    @DisplayName("Cannot transition from NEW to CLOSED directly")
    void testCannotSkipDirectlyToClosed() {
        assertThrows(InvalidStatusTransitionException.class, () ->
                engine.validateTransition(ticket, TicketStatus.CLOSED, manager)
        );
    }

    @Test
    @DisplayName("Cannot transition to ASSIGNED if ticket has no assignee")
    void testCannotMoveToAssignedWithoutAssignee() {
        ticket.setAssignee(null);
        assertThrows(BusinessRuleException.class, () ->
                engine.validateTransition(ticket, TicketStatus.ASSIGNED, manager)
        );
    }

    @Test
    @DisplayName("Engineer can transition ASSIGNED to IN_PROGRESS")
    void testEngineerCanStartWork() {
        ticket.setStatus(TicketStatus.ASSIGNED);
        assertDoesNotThrow(() ->
                engine.validateTransition(ticket, TicketStatus.IN_PROGRESS, engineer)
        );
    }

    @Test
    @DisplayName("Engineer can toggle IN_PROGRESS and WAITING_FOR_PARTS")
    void testWaitingForPartsCycle() {
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        assertDoesNotThrow(() ->
                engine.validateTransition(ticket, TicketStatus.WAITING_FOR_PARTS, engineer)
        );

        ticket.setStatus(TicketStatus.WAITING_FOR_PARTS);
        assertDoesNotThrow(() ->
                engine.validateTransition(ticket, TicketStatus.IN_PROGRESS, engineer)
        );
    }

    @Test
    @DisplayName("Engineer can resolve ticket, reporter can close ticket")
    void testResolveAndCloseFlow() {
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        assertDoesNotThrow(() ->
                engine.validateTransition(ticket, TicketStatus.RESOLVED, engineer)
        );

        ticket.setStatus(TicketStatus.RESOLVED);
        assertDoesNotThrow(() ->
                engine.validateTransition(ticket, TicketStatus.CLOSED, employee)
        );
    }

    @Test
    @DisplayName("Reporter can reopen resolved ticket back to IN_PROGRESS")
    void testReporterCanReopenResolvedTicket() {
        ticket.setStatus(TicketStatus.RESOLVED);
        assertDoesNotThrow(() ->
                engine.validateTransition(ticket, TicketStatus.IN_PROGRESS, employee)
        );
    }

    @Test
    @DisplayName("Engineer cannot close ticket - only reporter, manager or admin can")
    void testEngineerCannotCloseTicket() {
        ticket.setStatus(TicketStatus.RESOLVED);
        assertThrows(ForbiddenOperationException.class, () ->
                engine.validateTransition(ticket, TicketStatus.CLOSED, engineer)
        );
    }

    @Test
    @DisplayName("No transitions allowed once CLOSED")
    void testClosedIsTerminal() {
        ticket.setStatus(TicketStatus.CLOSED);
        List<TicketStatus> allowed = engine.getAllowedTransitions(ticket, admin);
        assertTrue(allowed.isEmpty());
        assertFalse(engine.getAllowedTransitions(ticket, manager).contains(TicketStatus.IN_PROGRESS));
    }
}
