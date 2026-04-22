package com.habittracker.repository;

import com.habittracker.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Integer> {
    List<Reminder> findByHabitId(int habitId);
    List<Reminder> findByEnabledTrue();
}
