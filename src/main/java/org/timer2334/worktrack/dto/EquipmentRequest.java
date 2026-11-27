package org.timer2334.worktrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;

import java.time.LocalDate;

public record EquipmentRequest(
        @NotBlank @Size(max = 50) String inventoryNumber,
        @NotBlank @Size(max = 150) String name,
        @NotNull EquipmentType type,
        @NotBlank @Size(max = 100) String serialNumber,
        @NotBlank @Size(max = 150) String location,
        @NotNull EquipmentStatus status,
        Long ownerId,
        LocalDate purchasedAt,
        Long version
) {
}
