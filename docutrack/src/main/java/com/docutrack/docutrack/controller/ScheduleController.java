package com.docutrack.docutrack.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.docutrack.docutrack.model.ScheduleDay;
import com.docutrack.docutrack.repository.ScheduleDayRepository;

@Controller
public class ScheduleController {

    private final ScheduleDayRepository scheduleRepository;

    public ScheduleController(ScheduleDayRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    private List<ScheduleDay> sortedDays() {
        return scheduleRepository.findAll().stream()
                .sorted(Comparator.comparing(ScheduleDay::getDayOfWeek))
                .toList();
    }

    // Visible to every logged-in user
    @GetMapping("/schedule")
    public String view(Model model) {
        List<ScheduleDay> days = sortedDays();
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        ScheduleDay todayDay = days.stream()
                .filter(d -> d.getDayOfWeek() == today)
                .findFirst()
                .orElse(null);

        model.addAttribute("days", days);
        model.addAttribute("today", today);
        model.addAttribute("todayDay", todayDay);
        return "schedule";
    }

    @GetMapping("/admin/schedule")
    public String edit(Model model) {
        model.addAttribute("days", sortedDays());
        return "admin/schedule";
    }

    @PostMapping("/admin/schedule/{id}")
    public String save(@PathVariable Long id,
                       @RequestParam(name = "open", required = false) String open,
                       @RequestParam(name = "openTime", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime openTime,
                       @RequestParam(name = "closeTime", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime closeTime,
                       @RequestParam(name = "note", defaultValue = "") String note,
                       RedirectAttributes ra) {
        ScheduleDay day = scheduleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        boolean isOpen = open != null;
        String cleanNote = note.trim();
        if (cleanNote.length() > 100) {
            ra.addFlashAttribute("error", "The note must be 100 characters or fewer.");
            return "redirect:/admin/schedule";
        }

        if (isOpen) {
            if (openTime == null || closeTime == null) {
                ra.addFlashAttribute("error", day.getDayName() + ": enter both an opening and a closing time.");
                return "redirect:/admin/schedule";
            }
            if (!closeTime.isAfter(openTime)) {
                ra.addFlashAttribute("error", day.getDayName() + ": closing time must be after opening time.");
                return "redirect:/admin/schedule";
            }
            day.setOpenTime(openTime);
            day.setCloseTime(closeTime);
        }
        day.setOpen(isOpen);
        day.setNote(cleanNote);
        scheduleRepository.save(day);

        ra.addFlashAttribute("success", day.getDayName() + " updated.");
        return "redirect:/admin/schedule";
    }
}