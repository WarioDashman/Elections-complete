package com.sem3_5.elections.dto;

import java.time.LocalDateTime;

public record NotificationDto(
        Long id,
        String type,
        String title,
        String body,
        Long partyId,
        String partyName,
        Long forumId,
        String actorId,
        String actorName,
        boolean read,
        LocalDateTime createdAt
) {}
