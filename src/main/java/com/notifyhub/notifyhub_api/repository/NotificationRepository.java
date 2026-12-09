package com.notifyhub.notifyhub_api.repository;

import com.notifyhub.notifyhub_api.entity.Notification;
import com.notifyhub.notifyhub_api.entity.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByStatusAndNextAttemptAtLessThanEqual(NotificationStatus status, Instant now);

    @Query("SELECT n FROM Notification n JOIN FETCH n.reminder WHERE n.user.id = :userId AND n.status IN :statuses ORDER BY n.triggeredAt DESC")
    List<Notification> findByUserIdAndStatusInWithReminder(
            @Param("userId") Long userId,
            @Param("statuses") List<NotificationStatus> statuses
    );

    List<Notification> findByReminderIdAndStatusIn(Long reminderId, List<NotificationStatus> statuses);
}
