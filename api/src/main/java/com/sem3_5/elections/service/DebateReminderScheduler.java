package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.DebateReminder;
import com.sem3_5.elections.repository.DebateReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Scheduled job that runs every morning at 08:00 and sends a reminder email
 * to each user who has set a "herinner mij" on a debate happening tomorrow.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DebateReminderScheduler {

    private final DebateReminderRepository reminderRepository;
    private final EmailService emailService;

    /** Runs every day at 08:00. */
    @Scheduled(cron = "0 0 8 * * *")
    public void sendDailyReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<DebateReminder> reminders = reminderRepository.findByDebateDate(tomorrow);

        if (reminders.isEmpty()) {
            log.debug("No debate reminders to send for {}", tomorrow);
            return;
        }

        log.info("Sending {} debate reminder(s) for {}", reminders.size(), tomorrow);

        String formattedDate = tomorrow.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("nl"))
                + " " + tomorrow.format(DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("nl")));

        for (DebateReminder reminder : reminders) {
            Account account = reminder.getAccount();
            if (account == null || account.getEmail() == null || account.getEmail().isBlank()) continue;

            emailService.sendDebateReminderNotification(
                    account.getEmail(),
                    account.getName(),
                    reminder.getDebateTitle(),
                    formattedDate,
                    reminder.getDebateTime()
            );
        }
    }
}
