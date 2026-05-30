package com.sem3_5.elections.api;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

@RestController
@RequestMapping(path = "/api/constituencies", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Constituency", description = "Endpoints related to constituencies")
public class ConstituencyController {

    private static final Logger logger =
            LoggerFactory.getLogger(ConstituencyController.class);

    private final ConstituencyService constituencyService;
    private final ConstituencyMapper constituencyMapper;

    @GetMapping
    @Operation(summary = "Get all constituencies")
    public ResponseEntity<List<ConstituencyResponse>> getConstituencies() {
        logger.info("GET /constituencies called");

        List<ConstituencyResponse> response =
                constituencyMapper.toResponseList(
                        constituencyService.getAllConstituencies()
                );

        logger.info("Returning {} constituencies", response.size());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{constituencyId}")
    @Operation(summary = "Get constituency by ID")
    public ResponseEntity<ConstituencyResponse> getConstituencyById(@PathVariable Long constituencyId) {
        logger.info("GET /constituencies/{} called", constituencyId);

        Constituency constituency =
                constituencyService.getConstituencyById(constituencyId);

        if (constituency == null) {

            logger.warn("Constituency not found with ID: {}", constituencyId);

            throw new ResourceNotFoundException(
                    "Constituency not found: " + constituencyId
            );
        }

        logger.debug("Returning constituency: {}",
                constituency.getName());

        return ResponseEntity.ok(
                constituencyMapper.toResponse(constituency)
        );
    }


    @GetMapping("/election/{electionId}")
    public ResponseEntity<List<ConstituencyResponse>> getByElectionId(
            @PathVariable
            @NotBlank(message = "ElectionId mag niet leeg zijn")
            @Pattern(regexp = "TK\\d{4}", message = "ElectionId moet format TK2023 hebben")
            String electionId) {

        logger.info("GET /constituencies/election/{} called", electionId);

        List<Constituency> constituencies =
                constituencyService.getByElectionId(electionId);

        logger.info("Returning {} constituencies for election {}",
                constituencies.size(),
                electionId);

        return ResponseEntity.ok(
                constituencies.stream()
                        .map(constituencyMapper::toResponse)
                        .toList()
        );
    }

}
