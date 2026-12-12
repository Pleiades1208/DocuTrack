package com.docutrack.docutrack.controller;

import com.docutrack.docutrack.model.Payment;
import com.docutrack.docutrack.repository.PaymentRepository;
import com.docutrack.docutrack.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ReceiptController {

    private final PaymentRepository paymentRepository;
    private final FileStorageService fileStorageService;

    public ReceiptController(PaymentRepository paymentRepository, FileStorageService fileStorageService) {
        this.paymentRepository = paymentRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/receipts/{filename:.+}")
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