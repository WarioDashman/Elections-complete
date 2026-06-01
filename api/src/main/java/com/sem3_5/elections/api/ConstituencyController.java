package com.sem3_5.elections.api;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
@Validated
public class ConstituencyController {

    private static final Logger logger =
            LoggerFactory.getLogger(ConstituencyController.class);

    private final ConstituencyService constituencyService;
    private final ConstituencyMapper constituencyMapper;

    @GetMapping
    @Operation(summary = "Get all constituencies")
    public ResponseEntity<List<ConstituencyResponse>> getConstituencies() {

        logger.info("GET /api/constituencies called");

        List<ConstituencyResponse> response =
                constituencyMapper.toResponseList(
                        constituencyService.getAllConstituencies()
                );

        logger.info("Returning {} constituencies", response.size());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{constituencyId}")
    @Operation(summary = "Get constituency by ID")
    public ResponseEntity<ConstituencyResponse> getConstituencyById(
            @PathVariable Long constituencyId) {

        logger.info("GET /api/constituencies/{} called", constituencyId);

        Constituency constituency =
                constituencyService.getConstituencyById(constituencyId);

        if (constituency == null) {
            logger.warn("Constituency not found with ID: {}", constituencyId);
            throw new ResourceNotFoundException(
                    "Constituency not found: " + constituencyId
            );
        }

        logger.debug("Returning constituency: {}", constituency.getName());

        return ResponseEntity.ok(
                constituencyMapper.toResponse(constituency)
        );
    }

    @GetMapping("/election/{electionId}")
    @Operation(summary = "Get constituencies by election ID")
    public ResponseEntity<List<ConstituencyResponse>> getByElectionId(

            @PathVariable
            @NotBlank(message = "ElectionId mag niet leeg zijn")
            @Pattern(
                    regexp = "TK\\d{4}",
                    message = "ElectionId moet format TK2023 hebben"
            )
            String electionId,

            Pageable pageable
    ) {

        logger.info("GET /api/constituencies/election/{} called (page={}, size={})",
                electionId,
                pageable.getPageNumber(),
                pageable.getPageSize()
        );

        List<ConstituencyResponse> response =
                constituencyService.getByElectionId(electionId, pageable)
                        .stream()
                        .map(constituencyMapper::toResponse)
                        .toList();

        logger.info("Returning {} constituencies for election {}",
                response.size(),
                electionId);

        return ResponseEntity.ok(response);
    }
}