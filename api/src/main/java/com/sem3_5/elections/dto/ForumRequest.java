package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for forum operations.
 * 
 * @author Ali Bahadur
 */
@Getter
@Setter
@NoArgsConstructor
public class ForumRequest {

    @NotBlank(message = "Titel mag niet leeg zijn")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Beschrijving mag niet leeg zijn")
    @Size(max = 2000)
    private String description;

    @NotBlank(message = "Type mag niet leeg zijn")
    private String type;

    @NotBlank(message = "Verkiezingsjaar mag niet leeg zijn")
    private String electionId;

    private UUID authorId;

    private Long partyId;
}
