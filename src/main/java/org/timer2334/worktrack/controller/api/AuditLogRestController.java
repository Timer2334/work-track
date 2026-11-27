package org.timer2334.worktrack.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.service.AuditLogService;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'ENGINEER')")
@Tag(name = "Audit Log", description = "System-wide and ticket change audit history")
public class AuditLogRestController {

    private final AuditLogService auditLogService;

    public AuditLogRestController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "Get paginated audit log entries")
    public Page<AuditLogResponse> list(
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return auditLogService.getAuditLogs(pageable);
    }

    @GetMapping("/tickets/{ticketId}")
    @Operation(summary = "Get audit logs for a specific ticket")
    public List<AuditLogResponse> listByTicket(@PathVariable Long ticketId) {
        return auditLogService.getTicketAuditLogs(ticketId);
    }
}
