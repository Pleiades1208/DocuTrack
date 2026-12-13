package com.docutrack.docutrack.controller;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.repository.DocumentRequestRepository;
import com.docutrack.docutrack.repository.PaymentRepository;

@Controller
@RequestMapping("/registrar")
public class RegistrarController {

    private final DocumentRequestRepository requestRepository;
    private final PaymentRepository paymentRepository;

    public RegistrarController(DocumentRequestRepository requestRepository,
                               PaymentRepository paymentRepository) {
        this.requestRepository = requestRepository;
        this.paymentRepository = paymentRepository;
    }

    private DocumentRequest findRequest(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) RequestStatus status, Model model) {
        List<DocumentRequest> requests = (status == null)
                ? requestRepository.findAllByOrderByCreatedAtDesc()
                : requestRepository.findByStatusOrderByCreatedAtDesc(status);

        Map<RequestStatus, Long> counts = new EnumMap<>(RequestStatus.class);
        for (RequestStatus s : RequestStatus.values()) {
            counts.put(s, requestRepository.countByStatus(s));
        }

        model.addAttribute("requests", requests);
        model.addAttribute("selected", status);
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("counts", counts);
        model.addAttribute("total", requestRepository.count());
        return "registrar/dashboard";
    }

    @GetMapping("/requests/{id}")
    public String detail(@PathVariable Long id, Model model) {
        DocumentRequest request = findRequest(id);
        model.addAttribute("req", request);
        model.addAttribute("payments", paymentRepository.findByRequestOrderBySubmittedAtDesc(request));
        return "registrar/request-detail";
    }

    // Payment verified: Under review -> Processing
    @PostMapping("/requests/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        return changeStatus(id, RequestStatus.UNDER_REVIEW, RequestStatus.PROCESSING,
                "Payment verified. The request is now being processed.", ra);
    }

    // Processing -> Ready for pickup
    @PostMapping("/requests/{id}/ready")
    public String ready(@PathVariable Long id, RedirectAttributes ra) {
        return changeStatus(id, RequestStatus.PROCESSING, RequestStatus.READY_FOR_PICKUP,
                "Marked as ready for pickup.", ra);
    }

    // Ready for pickup -> Released
    @PostMapping("/requests/{id}/release")
    public String release(@PathVariable Long id, RedirectAttributes ra) {
        return changeStatus(id, RequestStatus.READY_FOR_PICKUP, RequestStatus.RELEASED,
                "Marked as released to the student.", ra);
    }

    // Under review -> Rejected (a reason is required)
    @PostMapping("/requests/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam String reason,
                         RedirectAttributes ra) {
        String redirect = "redirect:/registrar/requests/" + id;
        String cleaned = reason == null ? "" : reason.trim();
        if (cleaned.isEmpty() || cleaned.length() > 255) {
            ra.addFlashAttribute("error", "Enter a reason for the rejection (up to 255 characters).");
            return redirect;
        }

        DocumentRequest request = findRequest(id);
        if (request.getStatus() != RequestStatus.UNDER_REVIEW) {
            ra.addFlashAttribute("error", "Only requests that are under review can be rejected.");
            return redirect;
        }
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(cleaned);
        requestRepository.save(request);

        ra.addFlashAttribute("success", "Request rejected. The student can see the reason and resubmit payment proof.");
        return redirect;
    }

    private String changeStatus(Long id, RequestStatus from, RequestStatus to,
                                String successMessage, RedirectAttributes ra) {
        String redirect = "redirect:/registrar/requests/" + id;
        DocumentRequest request = findRequest(id);

        if (request.getStatus() != from) {
            ra.addFlashAttribute("error",
                    "That action isn't available because this request is not '" + from.getLabel() + "'.");
            return redirect;
        }
        request.setStatus(to);
        requestRepository.save(request);
        ra.addFlashAttribute("success", successMessage);
        return redirect;
    }
}