package com.sem3_5.elections.dto;

import com.sem3_5.elections.model.Account.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO carrying account data.
 * 
 * @author Ali Bahadur
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {
    private UUID id;
    private String name;
    private String email;
    private Role role;
    private String profileColor;
    private String avatarUrl;
    private LocalDateTime memberSince;
    private boolean emailReplies;
    private boolean emailLikes;
    private boolean emailNews;
    private boolean emailFollowed;
}
