package org.timer2334.worktrack.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.timer2334.worktrack.dto.DashboardStatsResponse;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.security.CurrentUserService;
import org.timer2334.worktrack.service.AuditLogService;
import org.timer2334.worktrack.service.DashboardService;
import org.timer2334.worktrack.service.TicketService;

import java.util.List;

@Controller
public class DashboardWebController {

    private final DashboardService dashboardService;
    private final TicketService ticketService;
    private final AuditLogService auditLogService;
    private final CurrentUserService currentUserService;

    public DashboardWebController(DashboardService dashboardService,
                                  TicketService ticketService,
                                  AuditLogService auditLogService,
                                  CurrentUserService currentUserService) {
        this.dashboardService = dashboardService;
        this.ticketService = ticketService;
        this.auditLogService = auditLogService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardStatsResponse stats = dashboardService.getStats();
        List<TicketResponse> recentTickets = ticketService.getRecentTickets();

        model.addAttribute("stats", stats);
        model.addAttribute("recentTickets", recentTickets);
        model.addAttribute("recentAudits", auditLogService.getRecentAuditLogs());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "dashboard/index";
    }
}
