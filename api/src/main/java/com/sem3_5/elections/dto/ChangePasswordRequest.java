package com.sem3_5.elections.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for password change operations.
 * 
 * @author Ali Bahadur
 */
@Getter
@Setter
@NoArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Huidig wachtwoord is verplicht")
    private String currentPassword;

    @NotBlank(message = "Nieuw wachtwoord is verplicht")
    @Size(min = 6, message = "Wachtwoord moet minimaal 6 tekens bevatten")
    private String newPassword;
}
