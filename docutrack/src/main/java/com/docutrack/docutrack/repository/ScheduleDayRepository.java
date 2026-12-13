package com.docutrack.docutrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.docutrack.docutrack.model.ScheduleDay;

public interface ScheduleDayRepository extends JpaRepository<ScheduleDay, Long> {
}