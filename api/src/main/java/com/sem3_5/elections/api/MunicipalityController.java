package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public List<Municipality> getMunicipalities() {
        return municipalityService.getAllMunicipalities();
    }

    @GetMapping("/{municipalityId}")
    public Municipality getMunicipalityById(@PathVariable String municipalityId) {
        return municipalityService.getMunicipalityById(municipalityId);
    }
}
