package org.timer2334.worktrack.controller.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.security.CurrentUserService;
import org.timer2334.worktrack.service.AuditLogService;

@Controller
@RequestMapping("/audit")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'ENGINEER')")
public class AuditLogWebController {

    private final AuditLogService auditLogService;
    private final CurrentUserService currentUserService;

    public AuditLogWebController(AuditLogService auditLogService, CurrentUserService currentUserService) {
        this.auditLogService = auditLogService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String list(@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        Page<AuditLogResponse> page = auditLogService.getAuditLogs(pageable);
        model.addAttribute("page", page);
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "audit/list";
    }
}
