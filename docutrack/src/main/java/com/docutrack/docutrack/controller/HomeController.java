package com.docutrack.docutrack.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.docutrack.docutrack.model.Payment;
import com.docutrack.docutrack.repository.PaymentRepository;
import com.docutrack.docutrack.service.FileStorageService;

@Controller
public class HomeController {

    private final PaymentRepository paymentRepository;
    private final FileStorageService fileStorageService;

    public HomeController(PaymentRepository paymentRepository, FileStorageService fileStorageService) {
        this.paymentRepository = paymentRepository;
        this.fileStorageService = fileStorageService;
    }

    // Student and alumni login
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("portal", "student");
        return "login";
    }

    // Registrar and admin login
    @GetMapping("/staff/login")
    public String staffLogin(Model model) {
        model.addAttribute("portal", "staff");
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

    // Receipt images: only the owner of the request, registrar, or admin
    @GetMapping("/files/receipt/{filename}")
    public ResponseEntity<Resource> receipt(@PathVariable String filename, Authentication authentication) {
        Payment payment = paymentRepository.findByReceiptFilename(filename)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_REGISTRAR"));
        boolean owner = payment.getRequest().getUser().getEmail().equals(authentication.getName());
        if (!staff && !owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Resource resource = fileStorageService.load(filename);
        if (!resource.exists()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        MediaType type = filename.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(resource);
    }
}