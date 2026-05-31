package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.DebateResponse;
import com.sem3_5.elections.dto.FractieResponse;
import com.sem3_5.elections.dto.TkPersonProfileResponse;
import com.sem3_5.elections.service.DebateService;
import com.sem3_5.elections.service.FractieService;
import com.sem3_5.elections.service.TweedeKamerPersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing live parliamentary data from the Tweede Kamer OData API.
 *
 * <p>Groups three related read-only endpoints that all consume the same external
 * data source (tweedekamer.nl): upcoming debates, active party groups (fracties),
 * and individual MP profiles.</p>
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Tweede Kamer", description = "Live parliamentary data from tweedekamer.nl")
public class TweedeKamerController {

    private final DebateService debateService;
    private final FractieService fractieService;
    private final TweedeKamerPersonService personService;

    /**
     * Returns a list of upcoming Tweede Kamer debates fetched from the live OData API.
     *
     * @return list of upcoming debates
     */
    @GetMapping("/debates")
    @Operation(summary = "Get upcoming Tweede Kamer debates")
    public ResponseEntity<List<DebateResponse>> getUpcomingDebates() {
        return ResponseEntity.ok(debateService.getUpcomingDebates());
    }

    /**
     * Returns all currently active party groups (fracties) with their live seat counts.
     *
     * @return list of active fracties
     */
    @GetMapping("/fracties")
    @Operation(summary = "Get all active fracties with live seat counts")
    public ResponseEntity<List<FractieResponse>> getActiveFracties() {
        return ResponseEntity.ok(fractieService.getActiveFracties());
    }

    /**
     * Looks up an MP's committee memberships and side positions by name.
     * Returns 404 when no matching MP is found.
     *
     * @param firstName the MP's first name
     * @param lastName  the MP's last name
     * @return the MP's profile
     */
    @GetMapping("/tk/person-profile")
    @Operation(summary = "Look up an MP's committee memberships and side positions by name")
    public ResponseEntity<TkPersonProfileResponse> getPersonProfile(
            @Parameter(description = "First name of the MP") @RequestParam String firstName,
            @Parameter(description = "Last name of the MP")  @RequestParam String lastName) {
        TkPersonProfileResponse profile = personService.getProfile(firstName, lastName);
        if (profile == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(profile);
    }
}
