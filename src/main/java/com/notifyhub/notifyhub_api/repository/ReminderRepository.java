package com.notifyhub.notifyhub_api.repository;

import com.notifyhub.notifyhub_api.entity.Reminder;
import com.notifyhub.notifyhub_api.entity.enums.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByStatusAndNextTriggerAtLessThanEqual(ReminderStatus status, Instant now);

    List<Reminder> findByUserId(Long userId);
}
