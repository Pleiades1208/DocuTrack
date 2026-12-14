package com.docutrack.docutrack.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.docutrack.docutrack.model.DocumentRequest;
import com.docutrack.docutrack.model.RequestStatus;
import com.docutrack.docutrack.repository.DocumentRequestRepository;

@Controller
public class ReportController {

    // Statuses that mean the payment was checked and accepted
    private static final List<RequestStatus> PAYMENT_VERIFIED =
            List.of(RequestStatus.PROCESSING, RequestStatus.READY_FOR_PICKUP, RequestStatus.RELEASED);

    private final DocumentRequestRepository requestRepository;

    public ReportController(DocumentRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        List<DocumentRequest> all = requestRepository.findAllByOrderByCreatedAtDesc();
        long total = all.size();

        // Count per status
        Map<RequestStatus, Long> counts = new EnumMap<>(RequestStatus.class);
        for (RequestStatus s : RequestStatus.values()) {
            counts.put(s, 0L);
        }
        for (DocumentRequest r : all) {
            counts.merge(r.getStatus(), 1L, Long::sum);
        }

        // Money from requests whose payment was verified
        BigDecimal collected = all.stream()
                .filter(r -> PAYMENT_VERIFIED.contains(r.getStatus()))
                .map(DocumentRequest::getTotalFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Requests per month (newest first, up to 6 months)
        Map<YearMonth, Long> byMonth = new TreeMap<>(Comparator.reverseOrder());
        for (DocumentRequest r : all) {
            byMonth.merge(YearMonth.from(r.getCreatedAt()), 1L, Long::sum);
        }
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
        Map<String, Long> monthly = new LinkedHashMap<>();
        for (Map.Entry<YearMonth, Long> e : byMonth.entrySet()) {
            if (monthly.size() == 6) {
                break;
            }
            monthly.put(e.getKey().format(monthFormat), e.getValue());
        }
        long maxMonth = monthly.values().stream().mapToLong(Long::longValue).max().orElse(0);

        // Unresolved = everything not yet released, oldest first
        LocalDateTime now = LocalDateTime.now();
        List<PendingRow> pending = all.stream()
                .filter(r -> r.getStatus() != RequestStatus.RELEASED)
                .sorted(Comparator.comparing(DocumentRequest::getCreatedAt))
                .map(r -> new PendingRow(r, ChronoUnit.DAYS.between(r.getCreatedAt(), now)))
                .toList();

        model.addAttribute("total", total);
        model.addAttribute("released", counts.get(RequestStatus.RELEASED));
        model.addAttribute("unresolved", pending.size());
        model.addAttribute("collected", collected);
        model.addAttribute("statuses", RequestStatus.values());
        model.addAttribute("counts", counts);
        model.addAttribute("topDocuments", requestRepository.findDocumentCounts());
        model.addAttribute("monthly", monthly);
        model.addAttribute("maxMonth", maxMonth);
        model.addAttribute("pending", pending);
        return "reports";
    }

    public static class PendingRow {
        private final DocumentRequest request;
        private final long daysWaiting;

        public PendingRow(DocumentRequest request, long daysWaiting) {
            this.request = request;
            this.daysWaiting = daysWaiting;
        }

        public DocumentRequest getRequest() { return request; }
        public long getDaysWaiting() { return daysWaiting; }
    }
}