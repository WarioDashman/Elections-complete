package com.sem3_5.elections.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateNotificationPrefsRequest {
    private boolean emailReplies;
    private boolean emailLikes;
    private boolean emailNews;
}
