package com.sem3_5.elections.api;

import com.sem3_5.elections.exceptions.UnAuthorizedException;
import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.EmailService;
import com.sem3_5.elections.service.WikidataSyncService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin-only endpoints for maintenance tasks.
 * All endpoints require an authenticated admin JWT.
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin-only maintenance endpoints")
public class AdminController {

    private final WikidataSyncService wikidataSyncService;
    private final EmailService emailService;
    private final AccountRepository accountRepository;

    /**
     * Starts a background job that fetches Wikidata/Wikipedia enrichment data
     * for all parties and candidates and stores it directly in the database.
     *
     * Already-populated fields are skipped so it is safe to call multiple times.
     *
     * @param partyDelayMs     ms to wait between party API calls (default 500)
     * @param candidateDelayMs ms to wait between candidate API calls (default 300)
     */
    @PostMapping("/sync-wikidata")
    @Operation(summary = "Sync Wikidata enrichment data into Party and Candidate models")
    public ResponseEntity<Map<String, Object>> syncWikidata(
            @RequestParam(defaultValue = "500")  long partyDelayMs,
            @RequestParam(defaultValue = "300")  long candidateDelayMs,
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (!jwtInfo.isAdmin()) throw new UnAuthorizedException("Admin role required.");

        if (wikidataSyncService.isRunning()) {
            return ResponseEntity.accepted().body(Map.of(
                    "status",  "already_running",
                    "message", "A sync is already in progress."
            ));
        }

        wikidataSyncService.startSync(partyDelayMs, candidateDelayMs);

        return ResponseEntity.accepted().body(Map.of(
                "status",          "started",
                "partyDelayMs",    partyDelayMs,
                "candidateDelayMs", candidateDelayMs,
                "message",         "Sync started in background. Check API logs for progress."
        ));
    }

    /**
     * Sends a test email to the currently logged-in admin to verify the mail service is working.
     */
    @PostMapping("/test-mail")
    @Operation(summary = "Send a test email to the logged-in admin")
    public ResponseEntity<Map<String, Object>> sendTestMail(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (!jwtInfo.isAdmin()) throw new UnAuthorizedException("Admin role required.");

        Account admin = accountRepository.findById(jwtInfo.getAccountId().toString());
        if (admin == null || admin.getEmail() == null || admin.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status",  "error",
                    "message", "Admin account has no email address configured."
            ));
        }

        emailService.sendReplyNotification(
                admin.getEmail(),
                admin.getName(),
                "Test forumonderwerp",
                0L,
                "Testgebruiker"
        );

        return ResponseEntity.ok(Map.of(
                "status",  "sent",
                "to",      admin.getEmail(),
                "message", "Test email sent to " + admin.getEmail()
        ));
    }

    /**
     * Returns whether a Wikidata sync is currently running.
     */
    @GetMapping("/sync-wikidata/status")
    @Operation(summary = "Check if a Wikidata sync is currently running")
    public ResponseEntity<Map<String, Object>> syncStatus(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {

        if (!jwtInfo.isAdmin()) throw new UnAuthorizedException("Admin role required.");

        return ResponseEntity.ok(Map.of("running", wikidataSyncService.isRunning()));
    }
}
