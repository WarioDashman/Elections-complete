package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for profile colour update operations.
 */
/**
 * Request DTO for UpdateProfileColor operations.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateProfileColorRequest {

    @NotBlank(message = "Kleur mag niet leeg zijn")
    @Size(max = 20)
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Kleur moet een geldig hex-kleurcode zijn")
    private String profileColor;
}
