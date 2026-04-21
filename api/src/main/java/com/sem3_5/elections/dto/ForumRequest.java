package com.sem3_5.elections.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ForumRequest {
    private String title;
    private String description;
    private String userName;
}
