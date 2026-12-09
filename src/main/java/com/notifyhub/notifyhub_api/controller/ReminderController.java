package com.notifyhub.notifyhub_api.controller;

import com.notifyhub.notifyhub_api.dto.CreateReminderRequest;
import com.notifyhub.notifyhub_api.dto.ReminderResponse;
import com.notifyhub.notifyhub_api.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @PostMapping
    public ResponseEntity<ReminderResponse> createReminder(@Valid @RequestBody CreateReminderRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reminderService.createReminder(req));
    }

    @GetMapping
    public List<ReminderResponse> getAllReminders() {
        return reminderService.getAllReminders();
    }

    @GetMapping("/{id}")
    public ReminderResponse getReminderById(@PathVariable Long id) {
        return reminderService.getReminderById(id);
    }

    @PutMapping("/{id}")
    public ReminderResponse updateReminder(
            @PathVariable Long id,
            @Valid @RequestBody CreateReminderRequest req
    ) {
        return reminderService.updateReminder(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelReminder(@PathVariable Long id) {
        reminderService.cancelReminder(id);
        return ResponseEntity.noContent().build();
    }
}
