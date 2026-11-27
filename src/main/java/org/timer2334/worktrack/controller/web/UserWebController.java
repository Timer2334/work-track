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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.timer2334.worktrack.dto.CreateUserRequest;
import org.timer2334.worktrack.dto.UpdateUserRequest;
import org.timer2334.worktrack.dto.UserResponse;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.security.CurrentUserService;
import org.timer2334.worktrack.service.UserService;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserWebController {

    private final UserService userService;
    private final CurrentUserService currentUserService;

    public UserWebController(UserService userService, CurrentUserService currentUserService) {
        this.userService = userService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String list(@PageableDefault(size = 10, sort = "fullName", direction = Sort.Direction.ASC) Pageable pageable,
                       Model model) {
        Page<UserResponse> page = userService.getUsers(pageable);
        model.addAttribute("page", page);
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new CreateUserRequest("", "", "", "", "", Role.EMPLOYEE));
        model.addAttribute("roles", Role.values());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "users/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("userForm") CreateUserRequest form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Role.values());
            model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
            return "users/form";
        }
        userService.createUser(form);
        redirectAttributes.addFlashAttribute("successMessage", "user.created");
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        UserResponse user = userService.getById(id);
        UpdateUserRequest form = new UpdateUserRequest(
                user.fullName(),
                user.email(),
                user.department(),
                user.role(),
                user.enabled(),
                "",
                user.version()
        );
        model.addAttribute("userId", id);
        model.addAttribute("userForm", form);
        model.addAttribute("username", user.username());
        model.addAttribute("roles", Role.values());
        model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
        return "users/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("userForm") UpdateUserRequest form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            UserResponse user = userService.getById(id);
            model.addAttribute("userId", id);
            model.addAttribute("username", user.username());
            model.addAttribute("roles", Role.values());
            model.addAttribute("currentUser", currentUserService.getCurrentUserDetails());
            return "users/edit";
        }
        userService.updateUser(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "user.updated");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.toggleEnabled(id);
        redirectAttributes.addFlashAttribute("successMessage", "user.status.toggled");
        return "redirect:/admin/users";
    }
}
