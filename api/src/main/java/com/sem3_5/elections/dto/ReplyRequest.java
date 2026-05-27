package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for reply operations.
 */
/**
 * Request DTO for Reply operations.
 */
@Getter
@Setter
@NoArgsConstructor
public class ReplyRequest {

    @NotNull(message = "Forum ID is verplicht")
    private Long forumId;

    private Long parentReplyId;

    private UUID authorId;

    @NotBlank(message = "Inhoud mag niet leeg zijn")
    @Size(max = 2000)
    private String content;
}
