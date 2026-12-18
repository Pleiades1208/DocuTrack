package com.docutrack.docutrack.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.docutrack.docutrack.dto.RegisterForm;
import com.docutrack.docutrack.model.Role;
import com.docutrack.docutrack.model.User;
import com.docutrack.docutrack.repository.UserRepository;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        // The email is saved exactly as typed (only leading/trailing spaces are removed)
        String email = form.getEmail() == null ? "" : form.getEmail().trim();

        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        // Exact, case-sensitive match
        if (!result.hasFieldErrors("email") && userRepository.existsByEmail(email)) {
            result.rejectValue("email", "duplicate", "This email is already registered");
        }
        if (result.hasErrors()) {
            return "register";
        }

        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setSchoolId(form.getSchoolId() == null ? null : form.getSchoolId().trim());
        // Only STUDENT or ALUMNI can be chosen here, nobody can sign up as staff
        user.setRole("ALUMNI".equals(form.getUserType()) ? Role.ALUMNI : Role.STUDENT);
        userRepository.save(user);

        return "redirect:/login?registered";
    }
}