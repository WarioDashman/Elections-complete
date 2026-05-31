package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.dto.ConstituencyResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.ConstituencyMapper;
import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.service.ConstituencyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing constituency endpoints.
 *
 * @author Kyle Duttenhofer
 */
@RestController
@RequestMapping(path = "/constituencies", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Constituencies", description = "Endpoints for retrieving constituency data")
public class ConstituencyController {

    private final ConstituencyService constituencyService;
    private final ConstituencyMapper constituencyMapper;

    /**
     * Returns all constituencies in the database.
     *
     * @return list of all constituencies
     */
    @GetMapping
    @Operation(summary = "Get all constituencies")
    public ResponseEntity<List<ConstituencyResponse>> getConstituencies() {
        return ResponseEntity.ok(constituencyMapper.toResponseList(constituencyService.getAllConstituencies()));
    }

    /**
     * Returns a single constituency by its numeric ID.
     *
     * @param constituencyId the constituency ID
     * @return the constituency, or 404 when not found
     */
    @GetMapping("/{constituencyId}")
    @Operation(summary = "Get a constituency by ID")
    public ResponseEntity<ConstituencyResponse> getConstituencyById(
            @Parameter(description = "Constituency ID") @PathVariable Long constituencyId) {
        Constituency constituency = constituencyService.getConstituencyById(constituencyId);
        if (constituency == null) throw new ResourceNotFoundException("Constituency not found: " + constituencyId);
        return ResponseEntity.ok(constituencyMapper.toResponse(constituency));
    }

    /**
     * Returns all constituencies for a given election.
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @return list of constituencies for the election
     */
    @GetMapping("/election/{electionId}")
    @Operation(summary = "Get all constituencies for an election")
    public ResponseEntity<List<ConstituencyResponse>> getByElectionId(
            @Parameter(description = "Election identifier, e.g. TK2023") @PathVariable String electionId) {
        return ResponseEntity.ok(
                constituencyService.getByElectionId(electionId).stream()
                        .map(constituencyMapper::toResponse)
                        .toList());
    }
}
