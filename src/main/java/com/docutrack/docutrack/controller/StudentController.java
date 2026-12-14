package com.docutrack.docutrack.controller;

import java.io.IOException;
import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.docutrack.docutrack.dto.RequestForm;
import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.DocumentType;
import com.docutrack.docutrack.model.Payment;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.model.User;
import com.docutrack.docutrack.repository.DocumentRequestRepository;
import com.docutrack.docutrack.repository.DocumentTypeRepository;
import com.docutrack.docutrack.repository.PaymentRepository;
import com.docutrack.docutrack.repository.UserRepository;
import com.docutrack.docutrack.service.FileStorageService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserRepository userRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentRequestRepository requestRepository;
    private final PaymentRepository paymentRepository;
    private final FileStorageService fileStorageService;

    public StudentController(UserRepository userRepository,
                             DocumentTypeRepository documentTypeRepository,
                             DocumentRequestRepository requestRepository,
                             PaymentRepository paymentRepository,
                             FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.requestRepository = requestRepository;
        this.paymentRepository = paymentRepository;
        this.fileStorageService = fileStorageService;
    }

    private User currentUser(Principal principal) {
        return userRepository.findByEmail(principal.getName()).orElseThrow();
    }

    // A student can only open their own requests
    private DocumentRequest findOwnedRequest(Long id, Principal principal) {
        return requestRepository.findById(id)
                .filter(r -> r.getUser().getEmail().equals(principal.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        model.addAttribute("requests", requestRepository.findByUserOrderByCreatedAtDesc(currentUser(principal)));
        return "student/dashboard";
    }

    @GetMapping("/requests/new")
    public String newRequest(Model model) {
        model.addAttribute("form", new RequestForm());
        model.addAttribute("documentTypes", documentTypeRepository.findAll());
        return "student/request-form";
    }

    @PostMapping("/requests")
    public String createRequest(@Valid @ModelAttribute("form") RequestForm form,
                                BindingResult result,
                                Principal principal,
                                Model model) {
        DocumentType type = null;
        if (form.getDocumentTypeId() != null) {
            type = documentTypeRepository.findById(form.getDocumentTypeId()).orElse(null);
            if (type == null) {
                result.rejectValue("documentTypeId", "invalid", "Please choose a valid document");
            }
        }
        if (result.hasErrors()) {
            model.addAttribute("documentTypes", documentTypeRepository.findAll());
            return "student/request-form";
        }

        DocumentRequest request = new DocumentRequest();
        request.setUser(currentUser(principal));
        request.setDocumentType(type);
        request.setFeePerCopy(type.getFee());
        request.setCopies(form.getCopies());
        request.setPurpose(form.getPurpose().trim());
        request.setStatus(RequestStatus.PENDING_PAYMENT);
        requestRepository.save(request);

        return "redirect:/student/requests/" + request.getId();
    }

    @GetMapping("/requests/{id}")
    public String requestDetail(@PathVariable Long id, Principal principal, Model model) {
        DocumentRequest request = findOwnedRequest(id, principal);
        Payment payment = paymentRepository.findTopByRequestOrderBySubmittedAtDesc(request).orElse(null);

        boolean canPay = request.getStatus() == RequestStatus.PENDING_PAYMENT
                || request.getStatus() == RequestStatus.REJECTED;

        model.addAttribute("req", request);
        model.addAttribute("payment", payment);
        model.addAttribute("canPay", canPay);
        return "student/request-detail";
    }

    @PostMapping("/requests/{id}/payment")
    public String submitPayment(@PathVariable Long id,
                                @RequestParam String referenceNumber,
                                @RequestParam("receipt") MultipartFile receipt,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        DocumentRequest request = findOwnedRequest(id, principal);
        String redirect = "redirect:/student/requests/" + id;

        boolean canPay = request.getStatus() == RequestStatus.PENDING_PAYMENT
                || request.getStatus() == RequestStatus.REJECTED;
        if (!canPay) {
            redirectAttributes.addFlashAttribute("error", "Payment proof was already submitted for this request.");
            return redirect;
        }

        String reference = referenceNumber == null ? "" : referenceNumber.trim();
        if (reference.isEmpty() || reference.length() > 50) {
            redirectAttributes.addFlashAttribute("error", "Enter a reference number (up to 50 characters).");
            return redirect;
        }

        String filename;
        try {
            filename = fileStorageService.saveReceipt(receipt);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return redirect;
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "The file could not be saved. Please try again.");
            return redirect;
        }

        Payment payment = new Payment();
        payment.setRequest(request);
        payment.setReferenceNumber(reference);
        payment.setReceiptFilename(filename);
        payment.setAmount(request.getTotalFee());
        paymentRepository.save(payment);

        request.setStatus(RequestStatus.UNDER_REVIEW);
        request.setRejectionReason(null);
        requestRepository.save(request);

        redirectAttributes.addFlashAttribute("success", "Payment proof submitted. The registrar will review it.");
        return redirect;
    }
}