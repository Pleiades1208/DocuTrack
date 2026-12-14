package com.docutrack.docutrack.service;

import com.docutrack.docutrack.model.ActivityLog;
import com.docutrack.docutrack.model.User;
import com.docutrack.docutrack.repository.ActivityLogRepository;
import com.docutrack.docutrack.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ActivityLogService {

    private final ActivityLogRepository logRepository;
    private final UserRepository userRepository;

    public ActivityLogService(ActivityLogRepository logRepository, UserRepository userRepository) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
    }

    public void log(String action, Long requestId, String details) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = (auth != null) ? auth.getName() : "system";
        User actor = userRepository.findByEmail(email).orElse(null);

        ActivityLog entry = new ActivityLog();
        entry.setActorName(actor != null ? actor.getFullName() : email);
        entry.setActorRole(actor != null ? actor.getRole().name() : "SYSTEM");
        entry.setAction(action);
        entry.setRequestId(requestId);
        if (details != null && details.length() > 500) {
            details = details.substring(0, 500);
        }
        entry.setDetails(details);
        logRepository.save(entry);
    }
}