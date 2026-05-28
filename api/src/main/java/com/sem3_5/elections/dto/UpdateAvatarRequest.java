package com.sem3_5.elections.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAvatarRequest {

    @Size(max = 500, message = "Avatar URL mag maximaal 500 tekens bevatten")
    private String avatarUrl;
}
