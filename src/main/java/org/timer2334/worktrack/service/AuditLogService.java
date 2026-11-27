package org.timer2334.worktrack.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.dto.AuditLogResponse;
import org.timer2334.worktrack.mapper.TicketMapper;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.entity.TicketAuditLog;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.AuditAction;
import org.timer2334.worktrack.repository.TicketAuditLogRepository;

import java.util.List;

@Service
public class AuditLogService {

    private final TicketAuditLogRepository auditLogRepository;
    private final TicketMapper ticketMapper;

    public AuditLogService(TicketAuditLogRepository auditLogRepository, TicketMapper ticketMapper) {
        this.auditLogRepository = auditLogRepository;
        this.ticketMapper = ticketMapper;
    }

    @Transactional
    public void record(Ticket ticket,
                       User actor,
                       AuditAction action,
                       String fieldName,
                       String oldValue,
                       String newValue,
                       String details) {
        TicketAuditLog log = new TicketAuditLog();
        log.setTicket(ticket);
        log.setActor(actor);
        log.setAction(action);
        log.setFieldName(fieldName);
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getTicketAuditLogs(Long ticketId) {
        return auditLogRepository.findByTicketIdOrderByCreatedAtDesc(ticketId)
                .stream()
                .map(ticketMapper::toAuditLogResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable).map(ticketMapper::toAuditLogResponse);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getRecentAuditLogs() {
        return auditLogRepository.findTop15ByOrderByCreatedAtDesc()
                .stream()
                .map(ticketMapper::toAuditLogResponse)
                .toList();
    }
}
