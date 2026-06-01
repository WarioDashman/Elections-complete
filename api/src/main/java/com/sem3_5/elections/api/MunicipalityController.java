package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.dto.MunicipalityResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.MunicipalityMapper;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.service.MunicipalityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing municipality endpoints.
 *
 * @author Ali Bahadur
 */
@RestController
@RequestMapping(path = "/municipalities", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Municipality", description = "Endpoints related to municipalities")
public class MunicipalityController {
    private final MunicipalityService municipalityService;
    private final MunicipalityMapper municipalityMapper;

    /**
     * Returns all municipalities.
     *
     * @return list of all municipalities
     */
    @GetMapping
    @Operation(summary = "Get all municipalities")
    public ResponseEntity<List<MunicipalityResponse>> getMunicipalities() {
        return ResponseEntity.ok(municipalityMapper.toResponseList(municipalityService.getAllMunicipalities()));
    }

    /**
     * Returns a single municipality by its ID.
     *
     * @param municipalityId the municipality identifier
     * @return the municipality, or 404 when not found
     */
    @GetMapping("/{municipalityId}")
    @Operation(summary = "Get municipality by ID")
    public ResponseEntity<MunicipalityResponse> getMunicipalityById(
            @Parameter(description = "Municipality identifier") @PathVariable String municipalityId) {
        Municipality municipality = municipalityService.getMunicipalityById(municipalityId);
        if (municipality == null) throw new ResourceNotFoundException("Municipality not found: " + municipalityId);
        return ResponseEntity.ok(municipalityMapper.toResponse(municipality));
    }
}
