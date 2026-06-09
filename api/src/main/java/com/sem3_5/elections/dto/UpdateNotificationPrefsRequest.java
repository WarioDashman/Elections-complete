package com.sem3_5.elections.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for notification preference update operations.
 */
/**
 * Request DTO for UpdateNotificationPrefs operations.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateNotificationPrefsRequest {
    private boolean emailReplies;
    private boolean emailLikes;
    private boolean emailNews;
    private boolean emailFollowed;
}
