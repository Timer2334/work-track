package org.timer2334.worktrack.dto;

import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;

import java.time.Instant;
import java.time.LocalDate;

public record EquipmentResponse(
        Long id,
        String inventoryNumber,
        String name,
        EquipmentType type,
        String serialNumber,
        String location,
        EquipmentStatus status,
        Long ownerId,
        String ownerName,
        LocalDate purchasedAt,
        Instant updatedAt,
        Long version
) {
}
