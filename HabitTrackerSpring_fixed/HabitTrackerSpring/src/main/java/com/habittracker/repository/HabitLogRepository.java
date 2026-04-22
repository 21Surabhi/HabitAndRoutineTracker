package com.habittracker.repository;

import com.habittracker.model.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HabitLogRepository extends JpaRepository<HabitLog, Integer> {
    List<HabitLog> findByHabitIdOrderByLogDateDesc(int habitId);
    Optional<HabitLog> findByHabitIdAndLogDate(int habitId, LocalDate logDate);
    List<HabitLog> findAllByOrderByLogDateDesc();
}
