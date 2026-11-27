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
import org.timer2334.worktrack.dto.AssignTicketRequest;
import org.timer2334.worktrack.dto.ChangeTicketStatusRequest;
import org.timer2334.worktrack.dto.CreateCommentRequest;
import org.timer2334.worktrack.dto.CreateTicketRequest;
import org.timer2334.worktrack.dto.TicketDetailResponse;
import org.timer2334.worktrack.dto.TicketResponse;
import org.timer2334.worktrack.dto.UpdateTicketRequest;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.TicketPriority;
import org.timer2334.worktrack.model.enums.TicketStatus;
import org.timer2334.worktrack.security.CurrentUserService;
import org.timer2334.worktrack.service.EquipmentService;
import org.timer2334.worktrack.service.TicketService;
import org.timer2334.worktrack.service.UserService;

@Controller
@RequestMapping("/tickets")
public class TicketWebController {

    private final TicketService ticketService;
    private final EquipmentService equipmentService;
    private final UserService userService;
    private final CurrentUserService currentUserService;

    public TicketWebController(TicketService ticketService,
                               EquipmentService equipmentService,
                               UserService userService,
                               CurrentUserService currentUserService) {
        this.ticketService = ticketService;
        this.equipmentService = equipmentService;
        this.userService = userService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) Long reporterId,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        User currentUser = currentUserService.getCurrentUser();
        Page<TicketResponse> page = ticketService.findTickets(
                status, priority, assigneeId, reporterId, equipmentId, q, currentUser, pageable
        );

        model.addAttribute("page", page);
        model.addAttribute("status", status);
        model.addAttribute("priority", priority);
        model.addAttribute("assigneeId", assigneeId);
        model.addAttribute("reporterId", reporterId);
        model.addAttribute("equipmentId", equipmentId);
        model.addAttribute("q", q);
        model.addAttribute("engineers", userService.getActiveEngineers());
        model.addAttribute("statuses", TicketStatus.values());
        model.addAttribute("priorities", TicketPriority.values());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());

        return "tickets/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("ticketForm", new CreateTicketRequest("", "", TicketPriority.MEDIUM, null));
        model.addAttribute("equipments", equipmentService.findAvailableEquipment());
        model.addAttribute("priorities", TicketPriority.values());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "tickets/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("ticketForm") CreateTicketRequest form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("equipments", equipmentService.findAvailableEquipment());
            model.addAttribute("priorities", TicketPriority.values());
            model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
            return "tickets/form";
        }
        User currentUser = currentUserService.getCurrentUser();
        TicketResponse created = ticketService.createTicket(form, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "ticket.created");
        return "redirect:/tickets/" + created.id();
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        User currentUser = currentUserService.getCurrentUser();
        TicketDetailResponse details = ticketService.getTicketDetails(id, currentUser);

        model.addAttribute("detail", details);
        model.addAttribute("engineers", userService.getActiveEngineers());
        model.addAttribute("commentForm", new CreateCommentRequest("", false));
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "tickets/view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        User currentUser = currentUserService.getCurrentUser();
        TicketResponse ticket = ticketService.getById(id, currentUser);

        UpdateTicketRequest form = new UpdateTicketRequest(
                ticket.title(),
                ticket.description(),
                ticket.priority(),
                ticket.equipmentId(),
                ticket.version()
        );

        model.addAttribute("ticketId", id);
        model.addAttribute("ticketForm", form);
        model.addAttribute("equipments", equipmentService.findAvailableEquipment());
        model.addAttribute("priorities", TicketPriority.values());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "tickets/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("ticketForm") UpdateTicketRequest form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("ticketId", id);
            model.addAttribute("equipments", equipmentService.findAvailableEquipment());
            model.addAttribute("priorities", TicketPriority.values());
            model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
            return "tickets/edit";
        }
        User currentUser = currentUserService.getCurrentUser();
        ticketService.updateTicket(id, form, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "ticket.updated");
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public String assign(@PathVariable Long id,
                         @RequestParam Long engineerId,
                         @RequestParam Long version,
                         RedirectAttributes redirectAttributes) {
        User currentUser = currentUserService.getCurrentUser();
        ticketService.assignTicket(id, new AssignTicketRequest(engineerId, version), currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "ticket.assigned");
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam TicketStatus targetStatus,
                               @RequestParam(required = false) String comment,
                               @RequestParam Long version,
                               RedirectAttributes redirectAttributes) {
        User currentUser = currentUserService.getCurrentUser();
        ticketService.changeStatus(id, new ChangeTicketStatusRequest(targetStatus, comment, version), currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "ticket.status.updated");
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @Valid @ModelAttribute("commentForm") CreateCommentRequest form,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            User currentUser = currentUserService.getCurrentUser();
            ticketService.addComment(id, form, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "comment.added");
        }
        return "redirect:/tickets/" + id;
    }
}
