package com.docutrack.docutrack.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean registrar = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_REGISTRAR"));

        if (admin) return "redirect:/admin/dashboard";
        if (registrar) return "redirect:/registrar/dashboard";
        return "redirect:/student/dashboard";
    }
}