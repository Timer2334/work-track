package org.timer2334.worktrack.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.timer2334.worktrack.dto.AssignTicketRequest;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.dto.ChangeTicketStatusRequest;
import org.timer2334.worktrack.dto.CommentResponse;
import org.timer2334.worktrack.dto.CreateCommentRequest;
import org.timer2334.worktrack.dto.CreateTicketRequest;
import org.timer2334.worktrack.dto.TicketDetailResponse;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.dto.UpdateTicketRequest;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.security.CurrentUserService;
import org.timer2334.worktrack.service.TicketService;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@Tag(name = "Tickets", description = "Maintenance ticket lifecycle, assignment, comments and audit trail")
public class TicketRestController {

    private final TicketService ticketService;
    private final CurrentUserService currentUserService;

    public TicketRestController(TicketService ticketService, CurrentUserService currentUserService) {
        this.ticketService = ticketService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    @Operation(summary = "List tickets with pagination, sorting and filtering")
    public Page<TicketResponse> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) Long reporterId,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) String q,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.findTickets(status, priority, assigneeId, reporterId, equipmentId, q, currentUser, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full ticket details including allowed transitions, comments and audit log")
    public TicketDetailResponse getById(@PathVariable Long id) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.getTicketDetails(id, currentUser);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new maintenance ticket")
    public TicketResponse create(@Valid @RequestBody CreateTicketRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.createTicket(request, currentUser);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update ticket fields with optimistic locking check")
    public TicketResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTicketRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.updateTicket(id, request, currentUser);
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Assign an engineer to a ticket")
    public TicketResponse assign(@PathVariable Long id, @Valid @RequestBody AssignTicketRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.assignTicket(id, request, currentUser);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Transition ticket status according to workflow rules")
    public TicketResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeTicketStatusRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.changeStatus(id, request, currentUser);
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "List comments for a ticket")
    public List<CommentResponse> getComments(@PathVariable Long id) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.getTicketDetails(id, currentUser).comments();
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a comment or internal note to a ticket")
    public CommentResponse addComment(@PathVariable Long id, @Valid @RequestBody CreateCommentRequest request) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.addComment(id, request, currentUser);
    }

    @GetMapping("/{id}/audit")
    @Operation(summary = "Get audit history for a ticket")
    public List<AuditLogResponse> getAuditLog(@PathVariable Long id) {
        User currentUser = currentUserService.getCurrentUser();
        return ticketService.getTicketDetails(id, currentUser).auditLogs();
    }
}
