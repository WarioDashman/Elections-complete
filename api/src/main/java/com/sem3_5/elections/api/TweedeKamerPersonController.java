package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.TkPersonProfileResponse;
import com.sem3_5.elections.service.TweedeKamerPersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing Tweede Kamer person profile endpoints.
 * 
 * @author Ali Bahadur
 */
/**
 * REST controller exposing TweedeKamerPerson endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/tk")
@Tag(name = "Tweede Kamer", description = "Live MP profiles from the Tweede Kamer OData API")
public class TweedeKamerPersonController {

    private final TweedeKamerPersonService personService;

    @GetMapping("/person-profile")
    @Operation(summary = "Look up an MP's committee memberships and side positions by name")
    public ResponseEntity<TkPersonProfileResponse> getPersonProfile(
            @RequestParam String firstName,
            @RequestParam String lastName) {
        TkPersonProfileResponse profile = personService.getProfile(firstName, lastName);
        if (profile == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(profile);
    }
}
