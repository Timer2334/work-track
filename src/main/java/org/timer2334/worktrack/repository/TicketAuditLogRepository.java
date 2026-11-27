package org.timer2334.worktrack.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.timer2334.worktrack.model.entity.TicketAuditLog;

import java.util.List;

public interface TicketAuditLogRepository extends JpaRepository<TicketAuditLog, Long> {

    @EntityGraph(attributePaths = {"actor"})
    List<TicketAuditLog> findByTicketIdOrderByCreatedAtDesc(Long ticketId);

    @Override
    @EntityGraph(attributePaths = {"ticket", "actor"})
    Page<TicketAuditLog> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"ticket", "actor"})
    List<TicketAuditLog> findTop15ByOrderByCreatedAtDesc();
}
