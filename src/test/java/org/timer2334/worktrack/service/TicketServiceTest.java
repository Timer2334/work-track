package org.timer2334.worktrack.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.timer2334.worktrack.dto.ChangeTicketStatusRequest;
import org.timer2334.worktrack.dto.UpdateTicketRequest;
import org.timer2334.worktrack.mapper.TicketMapper;
import org.timer2334.worktrack.model.entity.Equipment;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.repository.EquipmentRepository;
import org.timer2334.worktrack.repository.TicketCommentRepository;
import org.timer2334.worktrack.repository.TicketRepository;
import org.timer2334.worktrack.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private EquipmentRepository equipmentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TicketCommentRepository commentRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private TicketWorkflowEngine workflowEngine;
    @Mock
    private TicketMapper ticketMapper;

    @InjectMocks
    private TicketService ticketService;

    @Test
    @DisplayName("Throws ObjectOptimisticLockingFailureException when ticket version mismatches during update")
    void testOptimisticLockingFailureOnUpdate() {
        User user = new User();
        user.setId(1L);
        user.setRole(Role.ADMIN);

        Equipment equipment = new Equipment();
        equipment.setId(10L);

        Ticket ticket = new Ticket();
        ticket.setId(100L);
        ticket.setVersion(2L);
        ticket.setEquipment(equipment);
        ticket.setReporter(user);

        when(ticketRepository.findWithDetailsById(100L)).thenReturn(Optional.of(ticket));

        UpdateTicketRequest request = new UpdateTicketRequest(
                "Updated Title",
                "Updated Description",
                TicketPriority.HIGH,
                10L,
                1L
        );

        assertThrows(ObjectOptimisticLockingFailureException.class, () ->
                ticketService.updateTicket(100L, request, user)
        );
    }

    @Test
    @DisplayName("Throws ObjectOptimisticLockingFailureException on status change with stale version")
    void testOptimisticLockingFailureOnStatusChange() {
        User user = new User();
        user.setId(2L);
        user.setRole(Role.ENGINEER);

        Ticket ticket = new Ticket();
        ticket.setId(101L);
        ticket.setVersion(5L);

        when(ticketRepository.findWithDetailsById(101L)).thenReturn(Optional.of(ticket));

        ChangeTicketStatusRequest request = new ChangeTicketStatusRequest(
                TicketStatus.IN_PROGRESS,
                "Starting work",
                4L
        );

        assertThrows(ObjectOptimisticLockingFailureException.class, () ->
                ticketService.changeStatus(101L, request, user)
        );
    }
}
