package org.timer2334.worktrack.mapper;

import org.springframework.stereotype.Component;
import org.timer2334.worktrack.dto.EquipmentResponse;
import org.timer2334.worktrack.model.entity.Equipment;

@Component
public class EquipmentMapper {

    public EquipmentResponse toResponse(Equipment equipment) {
        return new EquipmentResponse(
                equipment.getId(),
                equipment.getInventoryNumber(),
                equipment.getName(),
                equipment.getType(),
                equipment.getSerialNumber(),
                equipment.getLocation(),
                equipment.getStatus(),
                equipment.getOwner() != null ? equipment.getOwner().getId() : null,
                equipment.getOwner() != null ? equipment.getOwner().getFullName() : null,
                equipment.getPurchasedAt(),
                equipment.getUpdatedAt(),
                equipment.getVersion()
        );
    }
}
