package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;

import java.util.List;
import java.util.Map;

public record DashboardStatsResponse(
        long totalTickets,
        long openTickets,
        long unassignedTickets,
        long criticalOpenTickets,
        long resolvedTickets,
        long closedTickets,
        long totalEquipment,
        long equipmentInMaintenance,
        Map<TicketStatus, Long> ticketsByStatus,
        Map<TicketPriority, Long> ticketsByPriority,
        List<EngineerWorkload> engineerWorkloads
) {
    public record EngineerWorkload(
            Long engineerId,
            String engineerName,
            long activeCount,
            long completedCount
    ) {
    }
}
