package org.timer2334.worktrack.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.dto.AssignTicketRequest;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.dto.ChangeTicketStatusRequest;
import org.timer2334.worktrack.dto.CommentResponse;
import org.timer2334.worktrack.dto.CreateCommentRequest;
import org.timer2334.worktrack.dto.CreateTicketRequest;
import org.timer2334.worktrack.dto.TicketDetailResponse;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.dto.UpdateTicketRequest;
import org.timer2334.worktrack.exception.BusinessRuleException;
import org.timer2334.worktrack.exception.ForbiddenOperationException;
import org.timer2334.worktrack.exception.InvalidStatusTransitionException;
import org.timer2334.worktrack.exception.ResourceNotFoundException;
import org.timer2334.worktrack.mapper.TicketMapper;
import org.timer2334.worktrack.model.entity.Equipment;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.entity.TicketComment;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.AuditAction;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.repository.EquipmentRepository;
import org.timer2334.worktrack.repository.TicketCommentRepository;
import org.timer2334.worktrack.repository.TicketRepository;
import org.timer2334.worktrack.repository.UserRepository;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final TicketCommentRepository commentRepository;
    private final AuditLogService auditLogService;
    private final TicketWorkflowEngine workflowEngine;
    private final TicketMapper ticketMapper;

    public TicketService(TicketRepository ticketRepository,
                         EquipmentRepository equipmentRepository,
                         UserRepository userRepository,
                         TicketCommentRepository commentRepository,
                         AuditLogService auditLogService,
                         TicketWorkflowEngine workflowEngine,
                         TicketMapper ticketMapper) {
        this.ticketRepository = ticketRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.auditLogService = auditLogService;
        this.workflowEngine = workflowEngine;
        this.ticketMapper = ticketMapper;
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> findTickets(TicketStatus status,
                                            TicketPriority priority,
                                            Long assigneeId,
                                            Long reporterId,
                                            Long equipmentId,
                                            String query,
                                            User currentUser,
                                            Pageable pageable) {
        Long effectiveReporterId = currentUser.getRole() == Role.EMPLOYEE
                ? currentUser.getId()
                : reporterId;

        Specification<Ticket> spec = TicketSpecification.withFilters(
                status, priority, assigneeId, effectiveReporterId, equipmentId, query
        );
        return ticketRepository.findAll(spec, pageable).map(ticketMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TicketDetailResponse getTicketDetails(Long id, User currentUser) {
        Ticket ticket = findEntityWithDetails(id);
        ensureCanView(ticket, currentUser);

        List<TicketStatus> allowedTransitions = workflowEngine.getAllowedTransitions(ticket, currentUser);
        List<TicketComment> commentEntities = currentUser.getRole() == Role.EMPLOYEE
                ? commentRepository.findByTicketIdAndInternalNoteFalseOrderByCreatedAtAsc(id)
                : commentRepository.findByTicketIdOrderByCreatedAtAsc(id);

        List<CommentResponse> comments = commentEntities.stream()
                .map(ticketMapper::toCommentResponse)
                .toList();
        List<AuditLogResponse> auditLogs = auditLogService.getTicketAuditLogs(id);

        return new TicketDetailResponse(
                ticketMapper.toResponse(ticket),
                allowedTransitions,
                comments,
                auditLogs
        );
    }

    @Transactional(readOnly = true)
    public TicketResponse getById(Long id, User currentUser) {
        Ticket ticket = findEntityWithDetails(id);
        ensureCanView(ticket, currentUser);
        return ticketMapper.toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getRecentTickets() {
        return ticketRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(ticketMapper::toResponse)
                .toList();
    }

    @Transactional
    public TicketResponse createTicket(CreateTicketRequest request, User reporter) {
        Equipment equipment = equipmentRepository.findWithOwnerById(request.equipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found: " + request.equipmentId()));
        if (equipment.getStatus() == EquipmentStatus.DECOMMISSIONED) {
            throw new BusinessRuleException("Cannot create ticket for decommissioned equipment");
        }

        long seq = ticketRepository.nextTicketSequenceValue();
        Ticket ticket = new Ticket();
        ticket.setTicketNumber(String.format("WT-%04d", seq));
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setPriority(request.priority());
        ticket.setStatus(TicketStatus.NEW);
        ticket.setEquipment(equipment);
        ticket.setReporter(reporter);

        Ticket saved = ticketRepository.saveAndFlush(ticket);
        auditLogService.record(
                saved,
                reporter,
                AuditAction.CREATED,
                "status",
                null,
                TicketStatus.NEW.name(),
                "Ticket created for " + equipment.getInventoryNumber()
        );
        return ticketMapper.toResponse(saved);
    }

    @Transactional
    public TicketResponse updateTicket(Long id, UpdateTicketRequest request, User actor) {
        Ticket ticket = findEntityWithDetails(id);
        ensureCanEdit(ticket, actor);
        verifyVersion(ticket, request.version());

        Equipment newEquipment = equipmentRepository.findWithOwnerById(request.equipmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found: " + request.equipmentId()));
        if (newEquipment.getStatus() == EquipmentStatus.DECOMMISSIONED
                && !Objects.equals(ticket.getEquipment().getId(), newEquipment.getId())) {
            throw new BusinessRuleException("Cannot reassign ticket to decommissioned equipment");
        }

        String newTitle = request.title().trim();
        if (!ticket.getTitle().equals(newTitle)) {
            auditLogService.record(ticket, actor, AuditAction.UPDATED, "title", ticket.getTitle(), newTitle, null);
            ticket.setTitle(newTitle);
        }

        String newDescription = request.description().trim();
        if (!ticket.getDescription().equals(newDescription)) {
            auditLogService.record(ticket, actor, AuditAction.UPDATED, "description", null, null, "Description updated");
            ticket.setDescription(newDescription);
        }

        if (ticket.getPriority() != request.priority()) {
            auditLogService.record(
                    ticket,
                    actor,
                    AuditAction.UPDATED,
                    "priority",
                    ticket.getPriority().name(),
                    request.priority().name(),
                    null
            );
            ticket.setPriority(request.priority());
        }

        if (!Objects.equals(ticket.getEquipment().getId(), newEquipment.getId())) {
            auditLogService.record(
                    ticket,
                    actor,
                    AuditAction.UPDATED,
                    "equipment",
                    ticket.getEquipment().getInventoryNumber(),
                    newEquipment.getInventoryNumber(),
                    null
            );
            ticket.setEquipment(newEquipment);
        }

        return ticketMapper.toResponse(ticketRepository.saveAndFlush(ticket));
    }

    @Transactional
    public TicketResponse assignTicket(Long id, AssignTicketRequest request, User actor) {
        if (actor.getRole() != Role.MANAGER && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenOperationException("Only Manager or Admin can assign tickets");
        }

        Ticket ticket = findEntityWithDetails(id);
        verifyVersion(ticket, request.version());

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new InvalidStatusTransitionException("Cannot assign a closed ticket");
        }

        User engineer = userRepository.findById(request.engineerId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.engineerId()));
        if (engineer.getRole() != Role.ENGINEER || !engineer.isEnabled()) {
            throw new BusinessRuleException("Assignee must be an active user with ENGINEER role");
        }

        String oldAssignee = ticket.getAssignee() != null ? ticket.getAssignee().getUsername() : null;
        ticket.setAssignee(engineer);
        auditLogService.record(
                ticket,
                actor,
                AuditAction.ASSIGNED,
                "assignee",
                oldAssignee,
                engineer.getUsername(),
                "Assigned to " + engineer.getFullName()
        );

        if (ticket.getStatus() == TicketStatus.NEW) {
            ticket.setStatus(TicketStatus.ASSIGNED);
            auditLogService.record(
                    ticket,
                    actor,
                    AuditAction.STATUS_CHANGED,
                    "status",
                    TicketStatus.NEW.name(),
                    TicketStatus.ASSIGNED.name(),
                    "Automatically moved to ASSIGNED upon engineer assignment"
            );
        }

        return ticketMapper.toResponse(ticketRepository.saveAndFlush(ticket));
    }

    @Transactional
    public TicketResponse changeStatus(Long id, ChangeTicketStatusRequest request, User actor) {
        Ticket ticket = findEntityWithDetails(id);
        verifyVersion(ticket, request.version());

        TicketStatus previousStatus = ticket.getStatus();
        TicketStatus targetStatus = request.targetStatus();
        workflowEngine.validateTransition(ticket, targetStatus, actor);

        ticket.setStatus(targetStatus);
        if (targetStatus == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(Instant.now());
            if (request.comment() != null && !request.comment().isBlank()) {
                ticket.setResolutionSummary(request.comment().trim());
            }
        } else if (targetStatus == TicketStatus.CLOSED) {
            ticket.setClosedAt(Instant.now());
        } else if (targetStatus == TicketStatus.IN_PROGRESS && previousStatus == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(null);
            ticket.setClosedAt(null);
        }

        Ticket saved = ticketRepository.saveAndFlush(ticket);
        String commentText = request.comment() != null ? request.comment().trim() : null;

        auditLogService.record(
                saved,
                actor,
                AuditAction.STATUS_CHANGED,
                "status",
                previousStatus.name(),
                targetStatus.name(),
                commentText != null && !commentText.isBlank() ? commentText : null
        );

        if (commentText != null && !commentText.isBlank()) {
            TicketComment comment = new TicketComment();
            comment.setTicket(saved);
            comment.setAuthor(actor);
            comment.setBody(commentText);
            comment.setInternalNote(false);
            commentRepository.save(comment);
        }

        return ticketMapper.toResponse(saved);
    }

    @Transactional
    public CommentResponse addComment(Long id, CreateCommentRequest request, User actor) {
        Ticket ticket = findEntityWithDetails(id);
        ensureCanView(ticket, actor);

        if (request.internalNote() && actor.getRole() == Role.EMPLOYEE) {
            throw new ForbiddenOperationException("Employees cannot create internal notes");
        }

        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setAuthor(actor);
        comment.setBody(request.body().trim());
        comment.setInternalNote(request.internalNote());

        TicketComment saved = commentRepository.save(comment);
        auditLogService.record(
                ticket,
                actor,
                AuditAction.COMMENT_ADDED,
                null,
                null,
                null,
                request.internalNote() ? "Internal note added" : "Comment added"
        );
        return ticketMapper.toCommentResponse(saved);
    }

    private Ticket findEntityWithDetails(Long id) {
        return ticketRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + id));
    }

    private void ensureCanView(Ticket ticket, User user) {
        if (user.getRole() == Role.EMPLOYEE && !Objects.equals(ticket.getReporter().getId(), user.getId())) {
            throw new ForbiddenOperationException("You do not have access to this ticket");
        }
    }

    private void ensureCanEdit(Ticket ticket, User user) {
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.MANAGER) {
            return;
        }
        boolean isReporter = Objects.equals(ticket.getReporter().getId(), user.getId());
        if (user.getRole() == Role.EMPLOYEE && isReporter && ticket.getStatus() == TicketStatus.NEW) {
            return;
        }
        throw new ForbiddenOperationException("You do not have permission to edit this ticket");
    }

    private void verifyVersion(Ticket ticket, Long expectedVersion) {
        if (!Objects.equals(ticket.getVersion(), expectedVersion)) {
            throw new ObjectOptimisticLockingFailureException(Ticket.class, ticket.getId());
        }
    }
}
