package org.timer2334.worktrack.controller.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.timer2334.worktrack.dto.EquipmentRequest;
import org.timer2334.worktrack.dto.EquipmentResponse;
import org.timer2334.worktrack.model.enums.EquipmentStatus;
import org.timer2334.worktrack.model.enums.EquipmentType;
import org.timer2334.worktrack.security.CurrentUserService;
import org.timer2334.worktrack.service.EquipmentService;
import org.timer2334.worktrack.service.UserService;

@Controller
@RequestMapping("/equipment")
public class EquipmentWebController {

    private final EquipmentService equipmentService;
    private final UserService userService;
    private final CurrentUserService currentUserService;

    public EquipmentWebController(EquipmentService equipmentService,
                                  UserService userService,
                                  CurrentUserService currentUserService) {
        this.equipmentService = equipmentService;
        this.userService = userService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) EquipmentType type,
            @RequestParam(required = false) EquipmentStatus status,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "inventoryNumber", direction = Sort.Direction.ASC) Pageable pageable,
            Model model
    ) {
        Page<EquipmentResponse> page = equipmentService.findEquipment(type, status, q, pageable);
        model.addAttribute("page", page);
        model.addAttribute("type", type);
        model.addAttribute("status", status);
        model.addAttribute("q", q);
        model.addAttribute("types", EquipmentType.values());
        model.addAttribute("statuses", EquipmentStatus.values());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "equipment/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String newForm(Model model) {
        model.addAttribute("equipmentForm", new EquipmentRequest("", "", EquipmentType.COMPUTER, "", "", EquipmentStatus.ACTIVE, null, null, null));
        model.addAttribute("types", EquipmentType.values());
        model.addAttribute("statuses", EquipmentStatus.values());
        model.addAttribute("users", userService.getAllActiveUsers());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "equipment/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String create(@Valid @ModelAttribute("equipmentForm") EquipmentRequest form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", EquipmentType.values());
            model.addAttribute("statuses", EquipmentStatus.values());
            model.addAttribute("users", userService.getAllActiveUsers());
            model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
            return "equipment/form";
        }
        EquipmentResponse response = equipmentService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "equipment.created");
        return "redirect:/equipment/" + response.id();
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        EquipmentResponse equipment = equipmentService.getById(id);
        model.addAttribute("equipment", equipment);
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "equipment/view";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String editForm(@PathVariable Long id, Model model) {
        EquipmentResponse equipment = equipmentService.getById(id);
        EquipmentRequest form = new EquipmentRequest(
                equipment.inventoryNumber(),
                equipment.name(),
                equipment.type(),
                equipment.serialNumber(),
                equipment.location(),
                equipment.status(),
                equipment.ownerId(),
                equipment.purchasedAt(),
                equipment.version()
        );
        model.addAttribute("equipmentId", id);
        model.addAttribute("equipmentForm", form);
        model.addAttribute("types", EquipmentType.values());
        model.addAttribute("statuses", EquipmentStatus.values());
        model.addAttribute("users", userService.getAllActiveUsers());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "equipment/edit";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("equipmentForm") EquipmentRequest form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("equipmentId", id);
            model.addAttribute("types", EquipmentType.values());
            model.addAttribute("statuses", EquipmentStatus.values());
            model.addAttribute("users", userService.getAllActiveUsers());
            model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
            return "equipment/edit";
        }
        equipmentService.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "equipment.updated");
        return "redirect:/equipment/" + id;
    }

    @PostMapping("/{id}/decommission")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String decommission(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        equipmentService.decommission(id);
        redirectAttributes.addFlashAttribute("successMessage", "equipment.decommissioned");
        return "redirect:/equipment/" + id;
    }
}
