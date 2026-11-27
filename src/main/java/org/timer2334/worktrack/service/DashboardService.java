package org.timer2334.worktrack.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.dto.DashboardStatsResponse;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.repository.EquipmentRepository;
import org.timer2334.worktrack.repository.TicketRepository;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final List<TicketStatus> OPEN_STATUSES = List.of(
            TicketStatus.NEW,
            TicketStatus.ASSIGNED,
            TicketStatus.IN_PROGRESS,
            TicketStatus.WAITING_FOR_PARTS
    );

    private static final List<TicketStatus> COMPLETED_STATUSES = List.of(
            TicketStatus.RESOLVED,
            TicketStatus.CLOSED
    );

    private final TicketRepository ticketRepository;
    private final EquipmentRepository equipmentRepository;

    public DashboardService(TicketRepository ticketRepository, EquipmentRepository equipmentRepository) {
        this.ticketRepository = ticketRepository;
        this.equipmentRepository = equipmentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        long totalTickets = ticketRepository.count();
        long openTickets = ticketRepository.countByStatusIn(OPEN_STATUSES);
        long unassignedTickets = ticketRepository.countByStatus(TicketStatus.NEW);
        long criticalOpenTickets = ticketRepository.countByPriorityAndStatusNotIn(
                TicketPriority.CRITICAL,
                COMPLETED_STATUSES
        );
        long resolvedTickets = ticketRepository.countByStatus(TicketStatus.RESOLVED);
        long closedTickets = ticketRepository.countByStatus(TicketStatus.CLOSED);

        long totalEquipment = equipmentRepository.count();
        long equipmentInMaintenance = equipmentRepository.countByStatus(EquipmentStatus.IN_MAINTENANCE);

        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (Object[] row : ticketRepository.countGroupedByStatus()) {
            byStatus.put((TicketStatus) row[0], ((Number) row[1]).longValue());
        }

        Map<TicketPriority, Long> byPriority = new EnumMap<>(TicketPriority.class);
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority, 0L);
        }
        for (Object[] row : ticketRepository.countGroupedByPriority()) {
            byPriority.put((TicketPriority) row[0], ((Number) row[1]).longValue());
        }

        List<DashboardStatsResponse.EngineerWorkload> workloads = ticketRepository
                .findEngineerWorkloads(OPEN_STATUSES, COMPLETED_STATUSES)
                .stream()
                .map(row -> new DashboardStatsResponse.EngineerWorkload(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        row[2] != null ? ((Number) row[2]).longValue() : 0L,
                        row[3] != null ? ((Number) row[3]).longValue() : 0L
                ))
                .toList();

        return new DashboardStatsResponse(
                totalTickets,
                openTickets,
                unassignedTickets,
                criticalOpenTickets,
                resolvedTickets,
                closedTickets,
                totalEquipment,
                equipmentInMaintenance,
                byStatus,
                byPriority,
                workloads
        );
    }
}
