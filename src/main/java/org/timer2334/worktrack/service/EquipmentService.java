package org.timer2334.worktrack.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.dto.EquipmentRequest;
import org.timer2334.worktrack.dto.EquipmentResponse;
import org.timer2334.worktrack.exception.DuplicateResourceException;
import org.timer2334.worktrack.exception.ResourceNotFoundException;
import org.timer2334.worktrack.mapper.EquipmentMapper;
import org.timer2334.worktrack.model.entity.Equipment;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;
import org.timer2334.worktrack.repository.EquipmentRepository;
import org.timer2334.worktrack.repository.UserRepository;

import java.util.List;
import java.util.Objects;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;
    private final EquipmentMapper equipmentMapper;

    public EquipmentService(EquipmentRepository equipmentRepository,
                            UserRepository userRepository,
                            EquipmentMapper equipmentMapper) {
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
        this.equipmentMapper = equipmentMapper;
    }

    @Transactional(readOnly = true)
    public Page<EquipmentResponse> findEquipment(EquipmentType type,
                                                 EquipmentStatus status,
                                                 String query,
                                                 Pageable pageable) {
        Specification<Equipment> spec = EquipmentSpecification.withFilters(type, status, query);
        return equipmentRepository.findAll(spec, pageable).map(equipmentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> findAvailableEquipment() {
        return equipmentRepository.findByStatusNotOrderByNameAsc(EquipmentStatus.DECOMMISSIONED)
                .stream()
                .map(equipmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipmentResponse getById(Long id) {
        return equipmentMapper.toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public Equipment findEntityById(Long id) {
        return equipmentRepository.findWithOwnerById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found: " + id));
    }

    @Transactional
    public EquipmentResponse create(EquipmentRequest request) {
        String inventoryNumber = request.inventoryNumber().trim();
        String serialNumber = request.serialNumber().trim();

        if (equipmentRepository.existsByInventoryNumber(inventoryNumber)) {
            throw new DuplicateResourceException("Inventory number already exists: " + inventoryNumber);
        }
        if (equipmentRepository.existsBySerialNumber(serialNumber)) {
            throw new DuplicateResourceException("Serial number already exists: " + serialNumber);
        }

        Equipment equipment = new Equipment();
        applyFields(equipment, request, inventoryNumber, serialNumber);
        return equipmentMapper.toResponse(equipmentRepository.save(equipment));
    }

    @Transactional
    public EquipmentResponse update(Long id, EquipmentRequest request) {
        Equipment equipment = findEntityById(id);
        if (request.version() != null && !Objects.equals(equipment.getVersion(), request.version())) {
            throw new ObjectOptimisticLockingFailureException(Equipment.class, id);
        }

        String inventoryNumber = request.inventoryNumber().trim();
        String serialNumber = request.serialNumber().trim();

        if (!equipment.getInventoryNumber().equalsIgnoreCase(inventoryNumber)
                && equipmentRepository.existsByInventoryNumber(inventoryNumber)) {
            throw new DuplicateResourceException("Inventory number already exists: " + inventoryNumber);
        }
        if (!equipment.getSerialNumber().equalsIgnoreCase(serialNumber)
                && equipmentRepository.existsBySerialNumber(serialNumber)) {
            throw new DuplicateResourceException("Serial number already exists: " + serialNumber);
        }

        applyFields(equipment, request, inventoryNumber, serialNumber);
        return equipmentMapper.toResponse(equipmentRepository.saveAndFlush(equipment));
    }

    @Transactional
    public EquipmentResponse decommission(Long id) {
        Equipment equipment = findEntityById(id);
        equipment.setStatus(EquipmentStatus.DECOMMISSIONED);
        return equipmentMapper.toResponse(equipmentRepository.save(equipment));
    }

    private void applyFields(Equipment equipment,
                             EquipmentRequest request,
                             String inventoryNumber,
                             String serialNumber) {
        equipment.setInventoryNumber(inventoryNumber);
        equipment.setName(request.name().trim());
        equipment.setType(request.type());
        equipment.setSerialNumber(serialNumber);
        equipment.setLocation(request.location().trim());
        equipment.setStatus(request.status());
        equipment.setPurchasedAt(request.purchasedAt());

        if (request.ownerId() != null) {
            User owner = userRepository.findById(request.ownerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.ownerId()));
            equipment.setOwner(owner);
        } else {
            equipment.setOwner(null);
        }
    }
}
