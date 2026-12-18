package com.docutrack.docutrack.repository;

import java.time.DayOfWeek;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docutrack.docutrack.model.ScheduleDay;

public interface ScheduleDayRepository extends JpaRepository<ScheduleDay, Long> {
    Optional<ScheduleDay> findByDayOfWeek(DayOfWeek dayOfWeek);
}