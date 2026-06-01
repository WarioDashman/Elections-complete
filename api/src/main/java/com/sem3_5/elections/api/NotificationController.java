package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.NotificationDto;
import com.sem3_5.elections.security.JWToken;
import com.sem3_5.elections.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller exposing notification endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
@Tag(name = "Notifications", description = "In-app notifications for followed parties")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Returns the 50 most recent notifications for the authenticated user.
     *
     * @param jwtInfo the JWT of the authenticated user
     * @return list of notifications, ordered newest first
     */
    @GetMapping
    @Operation(summary = "Get notifications for the current user")
    public ResponseEntity<List<NotificationDto>> getNotifications(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(notificationService.getForAccount(jwtInfo.getAccountId()));
    }

    /**
     * Returns the number of unread notifications for the authenticated user.
     *
     * @param jwtInfo the JWT of the authenticated user
     * @return map containing the key "count" with the unread notification count
     */
    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        return ResponseEntity.ok(Map.of("count", notificationService.getUnreadCount(jwtInfo.getAccountId())));
    }

    /**
     * Marks all unread notifications for the authenticated user as read.
     *
     * @param jwtInfo the JWT of the authenticated user
     * @return 200 OK
     */
    @PostMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<Void> markAllRead(
            @RequestAttribute(name = JWToken.JWT_ATTRIBUTE_NAME) JWToken jwtInfo) {
        notificationService.markAllRead(jwtInfo.getAccountId());
        return ResponseEntity.ok().build();
    }
}
