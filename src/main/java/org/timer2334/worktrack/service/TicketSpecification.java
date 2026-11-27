package org.timer2334.worktrack.service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.timer2334.worktrack.model.entity.Ticket;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;

import java.util.ArrayList;
import java.util.List;

public final class TicketSpecification {

    private TicketSpecification() {
    }

    public static Specification<Ticket> withFilters(TicketStatus status,
                                                    TicketPriority priority,
                                                    Long assigneeId,
                                                    Long reporterId,
                                                    Long equipmentId,
                                                    String query) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (assigneeId != null) {
                predicates.add(cb.equal(root.get("assignee").get("id"), assigneeId));
            }
            if (reporterId != null) {
                predicates.add(cb.equal(root.get("reporter").get("id"), reporterId));
            }
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("equipment").get("id"), equipmentId));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                Predicate numberLike = cb.like(cb.lower(root.get("ticketNumber")), pattern);
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), pattern);
                Predicate equipmentNameLike = cb.like(cb.lower(root.get("equipment").get("name")), pattern);
                Predicate equipmentInvLike = cb.like(cb.lower(root.get("equipment").get("inventoryNumber")), pattern);
                predicates.add(cb.or(numberLike, titleLike, descLike, equipmentNameLike, equipmentInvLike));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
