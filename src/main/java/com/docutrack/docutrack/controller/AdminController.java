package com.docutrack.docutrack.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.docutrack.docutrack.dto.StaffForm;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.model.Role;
import com.docutrack.docutrack.model.User;
import com.docutrack.docutrack.repository.DocumentRequestRepository;
import com.docutrack.docutrack.repository.UserRepository;
import com.docutrack.docutrack.service.ActivityLogService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final List<Role> STAFF_ROLES = List.of(Role.REGISTRAR, Role.ADMIN);

    private final UserRepository userRepository;
    private final DocumentRequestRepository requestRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLog;

    public AdminController(UserRepository userRepository,
                           DocumentRequestRepository requestRepository,
                           PasswordEncoder passwordEncoder,
                           ActivityLogService activityLog) {
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityLog = activityLog;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalRequests", requestRepository.count());
        model.addAttribute("underReview", requestRepository.countByStatus(RequestStatus.UNDER_REVIEW));
        model.addAttribute("staffCount", userRepository.findByRoleInOrderByFullNameAsc(STAFF_ROLES).size());
        return "admin/dashboard";
    }

    @GetMapping("/staff")
    public String staff(Model model) {
        model.addAttribute("form", new StaffForm());
        model.addAttribute("staff", userRepository.findByRoleInOrderByFullNameAsc(STAFF_ROLES));
        return "admin/staff";
    }

    @PostMapping("/staff")
    public String createStaff(@Valid @ModelAttribute("form") StaffForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        // The email is saved exactly as typed (only leading/trailing spaces are removed)
        String email = form.getEmail() == null ? "" : form.getEmail().trim();

        Role role = null;
        if ("REGISTRAR".equals(form.getRole())) {
            role = Role.REGISTRAR;
        } else if ("ADMIN".equals(form.getRole())) {
            role = Role.ADMIN;
        } else {
            result.rejectValue("role", "invalid", "Choose Registrar or Admin");
        }
        // Exact, case-sensitive match
        if (!result.hasFieldErrors("email") && userRepository.existsByEmail(email)) {
            result.rejectValue("email", "duplicate", "This email is already registered");
        }
        if (result.hasErrors()) {
            model.addAttribute("staff", userRepository.findByRoleInOrderByFullNameAsc(STAFF_ROLES));
            return "admin/staff";
        }

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(role);
        userRepository.save(user);

        activityLog.log("Staff account created", null,
                user.getFullName() + " (" + user.getEmail() + ") as " + role);

        redirectAttributes.addFlashAttribute("success", "Account created for " + user.getFullName() + ".");
        return "redirect:/admin/staff";
    }

    @PostMapping("/staff/{id}/delete")
    public String deleteStaff(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (user.getRole() != Role.REGISTRAR) {
            redirectAttributes.addFlashAttribute("error", "Only registrar accounts can be removed here.");
        } else {
            activityLog.log("Staff account removed", null,
                    user.getFullName() + " (" + user.getEmail() + ")");
            userRepository.delete(user);
            redirectAttributes.addFlashAttribute("success", "Account removed.");
        }
        return "redirect:/admin/staff";
    }
}