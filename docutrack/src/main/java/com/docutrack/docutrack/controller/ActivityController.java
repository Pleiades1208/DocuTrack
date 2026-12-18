package com.docutrack.docutrack.controller;

import com.docutrack.docutrack.repository.ActivityLogRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ActivityController {

    private final ActivityLogRepository logRepository;

    public ActivityController(ActivityLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @GetMapping("/admin/activity")
    public String activity(Model model) {
        model.addAttribute("logs", logRepository.findTop100ByOrderByCreatedAtDesc());
        return "admin/activity";
    }
}