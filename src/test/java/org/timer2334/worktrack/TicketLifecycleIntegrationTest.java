package org.timer2334.worktrack;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.timer2334.worktrack.dto.AssignTicketRequest;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.dto.ChangeTicketStatusRequest;
import org.timer2334.worktrack.dto.CreateCommentRequest;
import org.timer2334.worktrack.dto.CreateTicketRequest;
import org.timer2334.worktrack.dto.CreateUserRequest;
import org.timer2334.worktrack.dto.EquipmentRequest;
import org.timer2334.worktrack.dto.EquipmentResponse;
import org.timer2334.worktrack.dto.TicketDetailResponse;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.dto.UserResponse;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.service.EquipmentService;
import org.timer2334.worktrack.service.TicketService;
import org.timer2334.worktrack.service.UserService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketLifecycleIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private TicketService ticketService;

    @Test
    @DisplayName("Complete ticket lifecycle with real PostgreSQL, Flyway, audit trail and optimistic locking")
    void testCompleteLifecycleAndAuditTrail() {
        UserResponse adminResp = userService.createUser(new CreateUserRequest(
                "integ_admin", "password123", "Admin User", "admin_integ@worktrack.local", "IT", Role.ADMIN
        ));
        UserResponse engineerResp = userService.createUser(new CreateUserRequest(
                "integ_engineer", "password123", "Engineer User", "engineer_integ@worktrack.local", "IT Ops", Role.ENGINEER
        ));
        UserResponse employeeResp = userService.createUser(new CreateUserRequest(
                "integ_employee", "password123", "Employee User", "employee_integ@worktrack.local", "Accounting", Role.EMPLOYEE
        ));

        User admin = userService.findEntityById(adminResp.id());
        User engineer = userService.findEntityById(engineerResp.id());
        User employee = userService.findEntityById(employeeResp.id());

        EquipmentResponse eq = equipmentService.create(new EquipmentRequest(
                "EQ-TEST-001",
                "Workstation Dell Precision",
                EquipmentType.COMPUTER,
                "SN-TEST-8899",
                "Building A, Room 101",
                EquipmentStatus.ACTIVE,
                employee.getId(),
                LocalDate.of(2024, 1, 10),
                null
        ));
        assertNotNull(eq.id());

        TicketResponse created = ticketService.createTicket(new CreateTicketRequest(
                "System reboot failure",
                "PC fails to boot into OS after software update",
                TicketPriority.HIGH,
                eq.id()
        ), employee);

        assertNotNull(created.id());
        assertTrue(created.ticketNumber().startsWith("WT-"));
        assertEquals(TicketStatus.NEW, created.status());

        TicketResponse assigned = ticketService.assignTicket(
                created.id(),
                new AssignTicketRequest(engineer.getId(), created.version()),
                admin
        );
        assertEquals(TicketStatus.ASSIGNED, assigned.status());
        assertEquals(engineer.getId(), assigned.assigneeId());

        TicketResponse inProgress = ticketService.changeStatus(
                assigned.id(),
                new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS, "Diagnosing RAM", assigned.version()),
                engineer
        );
        assertEquals(TicketStatus.IN_PROGRESS, inProgress.status());

        TicketResponse waitingParts = ticketService.changeStatus(
                inProgress.id(),
                new ChangeTicketStatusRequest(TicketStatus.WAITING_FOR_PARTS, "Ordered DDR5 module", inProgress.version()),
                engineer
        );
        assertEquals(TicketStatus.WAITING_FOR_PARTS, waitingParts.status());

        TicketResponse resumed = ticketService.changeStatus(
                waitingParts.id(),
                new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS, "Parts arrived, replacing module", waitingParts.version()),
                engineer
        );
        assertEquals(TicketStatus.IN_PROGRESS, resumed.status());

        TicketResponse resolved = ticketService.changeStatus(
                resumed.id(),
                new ChangeTicketStatusRequest(TicketStatus.RESOLVED, "RAM replaced and memtest passed without errors", resumed.version()),
                engineer
        );
        assertEquals(TicketStatus.RESOLVED, resolved.status());
        assertNotNull(resolved.resolvedAt());
        assertNotNull(resolved.resolutionSummary());

        assertThrows(ObjectOptimisticLockingFailureException.class, () ->
                ticketService.changeStatus(
                        resolved.id(),
                        new ChangeTicketStatusRequest(TicketStatus.CLOSED, "Closing", 0L),
                        employee
                )
        );

        TicketResponse closed = ticketService.changeStatus(
                resolved.id(),
                new ChangeTicketStatusRequest(TicketStatus.CLOSED, "Workstation checked by employee, working fine", resolved.version()),
                employee
        );
        assertEquals(TicketStatus.CLOSED, closed.status());
        assertNotNull(closed.closedAt());

        ticketService.addComment(
                closed.id(),
                new CreateCommentRequest("Warranty documentation archived", true),
                engineer
        );

        TicketDetailResponse details = ticketService.getTicketDetails(closed.id(), admin);
        List<AuditLogResponse> auditLogs = details.auditLogs();
        assertTrue(auditLogs.size() >= 5);
        assertEquals(6, details.comments().size());
        assertTrue(details.allowedTransitions().isEmpty());
    }
}
