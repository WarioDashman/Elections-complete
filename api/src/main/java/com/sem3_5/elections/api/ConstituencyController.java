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
@Tag(name = "Constituency", description = "Endpoints related to constituencies")
public class ConstituencyController {
    private final ConstituencyService constituencyService;
    private final ConstituencyMapper constituencyMapper;

    @GetMapping
    @Operation(summary = "Get all constituencies")
    public ResponseEntity<List<ConstituencyResponse>> getConstituencies() {
        return ResponseEntity.ok(constituencyMapper.toResponseList(constituencyService.getAllConstituencies()));
    }

    @GetMapping("/{constituencyId}")
    @Operation(summary = "Get constituency by ID")
    public ResponseEntity<ConstituencyResponse> getConstituencyById(@PathVariable Long constituencyId) {
        Constituency constituency = constituencyService.getConstituencyById(constituencyId);

        if (constituency == null) {
            throw new ResourceNotFoundException("Constituency not found: " + constituencyId);
        }

        return ResponseEntity.ok(constituencyMapper.toResponse(constituency));
    }

    @GetMapping("/election/{electionId}")
    public ResponseEntity<List<ConstituencyResponse>> getByElectionId(@PathVariable String electionId) {

        List<Constituency> constituencies = constituencyService.getByElectionId(electionId);

        return ResponseEntity.ok(
                constituencies.stream()
                        .map(constituencyMapper::toResponse)
                        .toList()
        );
    }


}
