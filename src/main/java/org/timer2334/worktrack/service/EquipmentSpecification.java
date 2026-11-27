package org.timer2334.worktrack.service;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.timer2334.worktrack.model.entity.Equipment;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;

import java.util.ArrayList;
import java.util.List;

public final class EquipmentSpecification {

    private EquipmentSpecification() {
    }

    public static Specification<Equipment> withFilters(EquipmentType type,
                                                       EquipmentStatus status,
                                                       String query) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.trim().toLowerCase() + "%";
                Predicate invLike = cb.like(cb.lower(root.get("inventoryNumber")), pattern);
                Predicate nameLike = cb.like(cb.lower(root.get("name")), pattern);
                Predicate serialLike = cb.like(cb.lower(root.get("serialNumber")), pattern);
                Predicate locationLike = cb.like(cb.lower(root.get("location")), pattern);
                predicates.add(cb.or(invLike, nameLike, serialLike, locationLike));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
