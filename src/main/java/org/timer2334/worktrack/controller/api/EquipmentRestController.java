package org.timer2334.worktrack.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.timer2334.worktrack.dto.EquipmentRequest;
import org.timer2334.worktrack.dto.EquipmentResponse;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;
import org.timer2334.worktrack.service.EquipmentService;

@RestController
@RequestMapping("/api/equipment")
@Tag(name = "Equipment", description = "Company equipment inventory management")
public class EquipmentRestController {

    private final EquipmentService equipmentService;

    public EquipmentRestController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    @Operation(summary = "List equipment with pagination, sorting and filtering")
    public Page<EquipmentResponse> list(
            @RequestParam(required = false) EquipmentType type,
            @RequestParam(required = false) EquipmentStatus status,
            @RequestParam(required = false) String q,
            @ParameterObject @PageableDefault(size = 10, sort = "inventoryNumber", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return equipmentService.findEquipment(type, status, q, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get equipment details by id")
    public EquipmentResponse getById(@PathVariable Long id) {
        return equipmentService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Register new equipment")
    public EquipmentResponse create(@Valid @RequestBody EquipmentRequest request) {
        return equipmentService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update equipment record")
    public EquipmentResponse update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return equipmentService.update(id, request);
    }

    @PatchMapping("/{id}/decommission")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Decommission equipment")
    public EquipmentResponse decommission(@PathVariable Long id) {
        return equipmentService.decommission(id);
    }
}
