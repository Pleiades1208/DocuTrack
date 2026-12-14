package com.docutrack.docutrack.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.repository.DocumentRequestRepository;
import com.docutrack.docutrack.repository.PaymentRepository;

@Controller
public class SlipController {

    private final DocumentRequestRepository requestRepository;
    private final PaymentRepository paymentRepository;

    public SlipController(DocumentRequestRepository requestRepository, PaymentRepository paymentRepository) {
        this.requestRepository = requestRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/requests/{id}/slip")
    public String slip(@PathVariable Long id, Authentication authentication, Model model) {
        DocumentRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_REGISTRAR"));
        boolean owner = request.getUser().getEmail().equals(authentication.getName());
        if (!staff && !owner) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        model.addAttribute("req", request);
        model.addAttribute("payment", paymentRepository.findTopByRequestOrderBySubmittedAtDesc(request).orElse(null));
        model.addAttribute("printedAt", LocalDateTime.now());
        return "slip";
    }
}