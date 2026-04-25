package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.service.DutchElectionService;
import com.sem3_5.elections.service.IMunicipalityService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/municipalities", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Municipality", description = "Endpoints related to municipalities")
public class MunicipalityController {
    private final DutchElectionService electionService;
    private final IMunicipalityService municipalityService;

    @GetMapping
    public ResponseEntity<List<Municipality>> getMunicipalities() {
        return ResponseEntity.ok(municipalityService.getAllMunicipalities());
    }

    @GetMapping("/{municipalityId}")
    public ResponseEntity<Municipality> getMunicipalityById(@PathVariable String municipalityId) {
        Municipality municipality = municipalityService.getMunicipalityById(municipalityId);

        if (municipality == null) {
            throw new ResourceNotFoundException("Municipality not found: " + municipalityId);
        }

        return ResponseEntity.ok(municipality);
    }
}
