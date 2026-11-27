package org.timer2334.worktrack.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    @Override
    @EntityGraph(attributePaths = {"equipment", "reporter", "assignee"})
    Page<Ticket> findAll(Specification<Ticket> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"equipment", "reporter", "assignee"})
    Optional<Ticket> findWithDetailsById(Long id);

    @Query(value = "SELECT nextval('ticket_number_seq')", nativeQuery = true)
    long nextTicketSequenceValue();

    long countByStatus(TicketStatus status);

    long countByStatusIn(Collection<TicketStatus> statuses);

    long countByPriorityAndStatusNotIn(TicketPriority priority, Collection<TicketStatus> statuses);

    @Query("""
            SELECT t.status, COUNT(t)
            FROM Ticket t
            GROUP BY t.status
            """)
    List<Object[]> countGroupedByStatus();

    @Query("""
            SELECT t.priority, COUNT(t)
            FROM Ticket t
            GROUP BY t.priority
            """)
    List<Object[]> countGroupedByPriority();

    @Query("""
            SELECT u.id, u.fullName,
                   SUM(CASE WHEN t.status IN :activeStatuses THEN 1 ELSE 0 END),
                   SUM(CASE WHEN t.status IN :completedStatuses THEN 1 ELSE 0 END)
            FROM User u
            LEFT JOIN Ticket t ON t.assignee = u
            WHERE u.role = org.timer2334.worktrack.model.enums.Role.ENGINEER AND u.enabled = true
            GROUP BY u.id, u.fullName
            ORDER BY u.fullName ASC
            """)
    List<Object[]> findEngineerWorkloads(Collection<TicketStatus> activeStatuses,
                                         Collection<TicketStatus> completedStatuses);

    @EntityGraph(attributePaths = {"equipment", "reporter", "assignee"})
    List<Ticket> findTop5ByOrderByCreatedAtDesc();
}
