package org.timer2334.worktrack.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.timer2334.worktrack.model.entity.Equipment;
import org.timer2334.worktrack.model.enums.EquipmentStatus;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long>, JpaSpecificationExecutor<Equipment> {

    @Override
    @EntityGraph(attributePaths = {"owner"})
    Page<Equipment> findAll(Specification<Equipment> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"owner"})
    Optional<Equipment> findWithOwnerById(Long id);

    List<Equipment> findByStatusNotOrderByNameAsc(EquipmentStatus status);

    boolean existsByInventoryNumber(String inventoryNumber);

    boolean existsBySerialNumber(String serialNumber);

    long countByStatus(EquipmentStatus status);
}
