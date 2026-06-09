package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.DebateReminderRequest;
import com.sem3_5.elections.dto.DebateReminderResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.DebateReminder;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.DebateReminderRepository;
import com.sem3_5.elections.security.JWToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing debate reminders.
 * Authenticated users can subscribe and unsubscribe to email reminders
 * for Tweede Kamer debates. The daily scheduler reads these records and
 * sends a reminder email one day before each debate.
 */
@RestController
@RequestMapping("/debates/reminders")
@RequiredArgsConstructor
@Tag(name = "Debate Reminders", description = "Subscribe to email reminders for debates")
public class DebateReminderController {

    private final DebateReminderRepository reminderRepository;
    private final AccountRepository accountRepository;

    /**
     * Returns all reminders for the currently authenticated user.
     */
    @GetMapping
    @Operation(summary = "Get my debate reminders")
    public ResponseEntity<List<DebateReminderResponse>> getMyReminders(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        List<DebateReminderResponse> result = reminderRepository.findByAccountId(jwtInfo.getAccountId())
                .stream()
                .map(r -> new DebateReminderResponse(r.getDebateId(), r.getDebateTitle(), r.getDebateDate(), r.getDebateTime()))
                .toList();
        return ResponseEntity.ok(result);
    }

    /**
     * Subscribes the current user to an email reminder for a debate.
     * Idempotent — calling it twice for the same debate has no effect.
     */
    @PostMapping
    @Operation(summary = "Add a debate reminder")
    public ResponseEntity<DebateReminderResponse> addReminder(
            @Valid @RequestBody DebateReminderRequest request,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (reminderRepository.existsByAccountIdAndDebateId(jwtInfo.getAccountId(), request.getDebateId())) {
            return ResponseEntity.ok(new DebateReminderResponse(
                    request.getDebateId(), request.getDebateTitle(),
                    request.getDebateDate(), request.getDebateTime()));
        }

        Account account = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (account == null) throw new ResourceNotFoundException("Account niet gevonden.");

        DebateReminder reminder = new DebateReminder();
        reminder.setAccount(account);
        reminder.setDebateId(request.getDebateId());
        reminder.setDebateTitle(request.getDebateTitle());
        reminder.setDebateDate(request.getDebateDate());
        reminder.setDebateTime(request.getDebateTime());
        reminderRepository.save(reminder);

        return ResponseEntity.status(201).body(new DebateReminderResponse(
                reminder.getDebateId(), reminder.getDebateTitle(),
                reminder.getDebateDate(), reminder.getDebateTime()));
    }

    /**
     * Removes the current user's reminder for a specific debate.
     */
    @DeleteMapping("/{debateId}")
    @Operation(summary = "Remove a debate reminder")
    public ResponseEntity<Void> removeReminder(
            @PathVariable String debateId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        reminderRepository.deleteByAccountIdAndDebateId(jwtInfo.getAccountId(), debateId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns whether the current user has set a reminder for a specific debate.
     */
    @GetMapping("/{debateId}")
    @Operation(summary = "Check if reminder is set for a debate")
    public ResponseEntity<Boolean> isReminded(
            @PathVariable String debateId,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(reminderRepository.existsByAccountIdAndDebateId(jwtInfo.getAccountId(), debateId));
    }
}
