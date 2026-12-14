package com.docutrack.docutrack.config;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.docutrack.docutrack.model.DocumentType;
import com.docutrack.docutrack.model.Role;
import com.docutrack.docutrack.model.ScheduleDay;
import com.docutrack.docutrack.model.User;
import com.docutrack.docutrack.repository.DocumentTypeRepository;
import com.docutrack.docutrack.repository.ScheduleDayRepository;
import com.docutrack.docutrack.repository.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DocumentTypeRepository documentTypeRepository;
    private final ScheduleDayRepository scheduleDayRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      DocumentTypeRepository documentTypeRepository,
                      ScheduleDayRepository scheduleDayRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.documentTypeRepository = documentTypeRepository;
        this.scheduleDayRepository = scheduleDayRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@docutrack.com")) {
            User admin = new User();
            admin.setFullName("System Administrator");
            admin.setEmail("admin@docutrack.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }

        if (!userRepository.existsByEmail("registrar@docutrack.com")) {
            User registrar = new User();
            registrar.setFullName("Test Registrar");
            registrar.setEmail("registrar@docutrack.com");
            registrar.setPassword(passwordEncoder.encode("registrar123"));
            registrar.setRole(Role.REGISTRAR);
            userRepository.save(registrar);
        }

        if (documentTypeRepository.count() == 0) {
            documentTypeRepository.save(new DocumentType("Transcript of Records", new BigDecimal("150.00"), "Official copy of your grades"));
            documentTypeRepository.save(new DocumentType("Certificate of Enrollment", new BigDecimal("50.00"), "Proof that you are currently enrolled"));
            documentTypeRepository.save(new DocumentType("Good Moral Certificate", new BigDecimal("75.00"), "Certificate of good moral character"));
            documentTypeRepository.save(new DocumentType("Certificate of Graduation", new BigDecimal("100.00"), "Proof of graduation"));
            documentTypeRepository.save(new DocumentType("Diploma (Certified True Copy)", new BigDecimal("200.00"), "Certified copy of your diploma"));
        }

        if (scheduleDayRepository.count() == 0) {
            for (DayOfWeek day : DayOfWeek.values()) {
                boolean weekday = day.getValue() <= 5;
                scheduleDayRepository.save(new ScheduleDay(
                        day, weekday, LocalTime.of(8, 0), LocalTime.of(17, 0), weekday ? "" : "Closed"));
            }
        }
    }
}