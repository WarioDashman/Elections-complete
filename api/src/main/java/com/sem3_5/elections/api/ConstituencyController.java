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
import com.sem3_5.elections.service.IConstituencyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/constituencies", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Constituency", description = "Endpoints related to constituencies")
public class ConstituencyController {
    private final IConstituencyService constituencyService;
    private final ConstituencyMapper constituencyMapper;

    @GetMapping
    @Operation(summary = "Get all constituencies")
    public ResponseEntity<List<ConstituencyResponse>> getConstituencies() {
        return ResponseEntity.ok(constituencyMapper.toResponseList(constituencyService.getAllConstituencies()));
    }

    @GetMapping("/{constituencyId}")
    @Operation(summary = "Get constituency by ID")
    public ResponseEntity<ConstituencyResponse> getConstituencyById(@PathVariable String constituencyId) {
        Constituency constituency = constituencyService.getConstituencyById(constituencyId);

        if (constituency == null) {
            throw new ResourceNotFoundException("Constituency not found: " + constituencyId);
        }

        return ResponseEntity.ok(constituencyMapper.toResponse(constituency));
    }

    @GetMapping("/election/{electionId}/contest/{contestId}")
    @Operation(summary = "Get constituency by election ID and contest ID")
    public ResponseEntity<ConstituencyResponse> getByElectionIdAndContestId(
            @PathVariable String electionId,
            @PathVariable Long contestId) {

        Constituency constituency = constituencyService
                .getByElectionIdAndContestId(electionId, contestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Constituency not found for electionId: " + electionId + " and contestId: " + contestId
                ));

        return ResponseEntity.ok(constituencyMapper.toResponse(constituency));
    }

    @GetMapping("/contest/{contestId}")
    @Operation(summary = "Get constituency by contest ID")
    public ResponseEntity<ConstituencyResponse> getByContestId(@PathVariable Long contestId) {

        Constituency constituency = constituencyService.getByContestId(contestId);

        if (constituency == null) {
            throw new ResourceNotFoundException("Constituency not found: " + contestId);
        }

        return ResponseEntity.ok(constituencyMapper.toResponse(constituency));
    }

    @GetMapping("/contest/{electionId}")
    @Operation(summary = "Get constituency by contest ID")
    public ResponseEntity<ConstituencyResponse> getByElectionId(@PathVariable Long electionId) {

        Constituency constituency = constituencyService.getByElectionId(electionId);

        if (constituency == null) {
            throw new ResourceNotFoundException("Constituency not found: " + electionId);
        }

        return ResponseEntity.ok(constituencyMapper.toResponse(constituency));
    }

}
