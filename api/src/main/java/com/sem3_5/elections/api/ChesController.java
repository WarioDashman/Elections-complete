package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.ChesPartyResponse;
import com.sem3_5.elections.service.ChesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing endpoints for retrieving party positions from the Chapel Hill Expert Survey 2024.
 *
 * <p>Currently only supports retrieving CHES data for Dutch parties, but can be extended in the future to support other countries as well.</p>
 *
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ches")
@Tag(name = "CHES", description = "Party positions from the Chapel Hill Expert Survey 2024")
public class ChesController {

    private final ChesService chesService;

    /**
     * Returns CHES 2024 data for all Dutch parties.
     *
     * @return list of CHES party responses
     */
    @GetMapping("/nl-parties")
    @Operation(summary = "Get CHES 2024 data for all Dutch parties")
    public ResponseEntity<List<ChesPartyResponse>> getNlParties() {
        return ResponseEntity.ok(chesService.getNlParties());
    }
}
