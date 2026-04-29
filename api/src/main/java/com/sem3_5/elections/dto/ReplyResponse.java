package com.sem3_5.elections.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyResponse {
    private Long id;
    private Long forumId;
    private AccountResponse author;
    private String content;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}
