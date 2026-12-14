package com.docutrack.docutrack.controller;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.Payment;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.model.ScheduleDay;
import com.docutrack.docutrack.repository.ActivityLogRepository;
import com.docutrack.docutrack.repository.DocumentRequestRepository;
import com.docutrack.docutrack.repository.PaymentRepository;
import com.docutrack.docutrack.repository.ScheduleDayRepository;
import com.docutrack.docutrack.service.ActivityLogService;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequestMapping("/registrar")
public class RegistrarController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter PICKUP_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a", Locale.ENGLISH);

    private final DocumentRequestRepository requestRepository;
    private final PaymentRepository paymentRepository;
    private final ScheduleDayRepository scheduleRepository;
    private final ActivityLogRepository activityLogRepository;
    private final ActivityLogService activityLog;

    public RegistrarController(DocumentRequestRepository requestRepository,
                               PaymentRepository paymentRepository,
                               ScheduleDayRepository scheduleRepository,
                               ActivityLogRepository activityLogRepository,
                               ActivityLogService activityLog) {
        this.requestRepository = requestRepository;
        this.paymentRepository = paymentRepository;
        this.scheduleRepository = scheduleRepository;
        this.activityLogRepository = activityLogRepository;
        this.activityLog = activityLog;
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
        model.addAttribute("logs", activityLogRepository.findByRequestIdOrderByCreatedAtDesc(id));
        model.addAttribute("today", LocalDate.now().toString());
        return "registrar/request-detail";
    }

    // Payment verified: Under review -> Processing
    @PostMapping("/requests/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        DocumentRequest request = moveStatus(id, RequestStatus.UNDER_REVIEW, RequestStatus.PROCESSING, ra);
        if (request != null) {
            String reference = paymentRepository.findTopByRequestOrderBySubmittedAtDesc(request)
                    .map(Payment::getReferenceNumber).orElse("n/a");
            activityLog.log("Payment approved", id,
                    "Reference no. " + reference + ", PHP " + request.getTotalFee());
            ra.addFlashAttribute("success", "Payment verified. The request is now being processed.");
        }
        return "redirect:/registrar/requests/" + id;
    }

    // Processing -> Ready for pickup (with a pickup schedule), or reschedule if already ready
    @PostMapping("/requests/{id}/ready")
    public String ready(@PathVariable Long id,
                        @RequestParam(required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
                        @RequestParam(required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime pickupTime,
                        RedirectAttributes ra) {
        String redirect = "redirect:/registrar/requests/" + id;
        DocumentRequest request = findRequest(id);
        RequestStatus current = request.getStatus();

        if (current != RequestStatus.PROCESSING && current != RequestStatus.READY_FOR_PICKUP) {
            ra.addFlashAttribute("error", "That action isn't available for this request's current status.");
            return redirect;
        }

        String problem = validatePickup(pickupDate, pickupTime);
        if (problem != null) {
            ra.addFlashAttribute("error", problem);
            return redirect;
        }

        boolean reschedule = current == RequestStatus.READY_FOR_PICKUP;
        LocalDateTime when = LocalDateTime.of(pickupDate, pickupTime);
        request.setStatus(RequestStatus.READY_FOR_PICKUP);
        request.setPickupAt(when);
        requestRepository.save(request);

        activityLog.log(reschedule ? "Pickup rescheduled" : "Marked ready for pickup", id,
                "Pickup: " + when.format(PICKUP_FORMAT));
        ra.addFlashAttribute("success",
                (reschedule ? "Pickup rescheduled to " : "Marked as ready. Pickup scheduled for ")
                        + when.format(PICKUP_FORMAT) + ".");
        return redirect;
    }

    // Ready for pickup -> Released
    @PostMapping("/requests/{id}/release")
    public String release(@PathVariable Long id, RedirectAttributes ra) {
        DocumentRequest request = moveStatus(id, RequestStatus.READY_FOR_PICKUP, RequestStatus.RELEASED, ra);
        if (request != null) {
            activityLog.log("Marked as released", id, "Document handed over to the requester");
            ra.addFlashAttribute("success", "Marked as released to the student.");
        }
        return "redirect:/registrar/requests/" + id;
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

        activityLog.log("Request rejected", id, "Reason: " + cleaned);
        ra.addFlashAttribute("success", "Request rejected. The student can see the reason and resubmit payment proof.");
        return redirect;
    }

    // Moves a request from one status to the next, or sets an error and returns null
    private DocumentRequest moveStatus(Long id, RequestStatus from, RequestStatus to, RedirectAttributes ra) {
        DocumentRequest request = findRequest(id);
        if (request.getStatus() != from) {
            ra.addFlashAttribute("error",
                    "That action isn't available because this request is not '" + from.getLabel() + "'.");
            return null;
        }
        request.setStatus(to);
        return requestRepository.save(request);
    }

    // Returns an error message, or null when the pickup slot is fine
    private String validatePickup(LocalDate date, LocalTime time) {
        if (date == null || time == null) {
            return "Choose a pickup date and time.";
        }
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            return "The pickup time can't be in the past.";
        }
        ScheduleDay day = scheduleRepository.findByDayOfWeek(date.getDayOfWeek()).orElse(null);
        if (day == null || !day.isOpen() || day.getOpenTime() == null || day.getCloseTime() == null) {
            String name = (day != null) ? day.getDayName() : date.getDayOfWeek().toString();
            return "The campus is closed on " + name + ". Choose an open day (see the Campus schedule).";
        }
        if (time.isBefore(day.getOpenTime()) || !time.isBefore(day.getCloseTime())) {
            return "On " + day.getDayName() + " pickup must be between "
                    + day.getOpenTime().format(TIME_FORMAT) + " and "
                    + day.getCloseTime().format(TIME_FORMAT) + ".";
        }
        return null;
    }
}