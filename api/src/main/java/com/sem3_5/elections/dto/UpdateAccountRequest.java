package com.sem3_5.elections.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for account update operations.
 */
/**
 * Request DTO for UpdateAccount operations.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateAccountRequest {

    @NotBlank(message = "Naam mag niet leeg zijn")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "E-mailadres mag niet leeg zijn")
    @Email(message = "Ongeldig e-mailadres")
    private String email;

    @Size(max = 500, message = "Avatar URL mag maximaal 500 tekens bevatten")
    private String avatarUrl;
}
