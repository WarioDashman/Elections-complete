package com.sem3_5.elections.api;

import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.model.PollingStation;
import com.sem3_5.elections.service.PollingStationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing polling station endpoints.
 * 
 * @author Meshano Fransman
 */
/**
 * REST controller exposing PollingStation endpoints.
 */
@RestController
@RequestMapping(path = "/pollingstations", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "PollingStation", description = "Endpoints related to polling stations")
public class PollingStationController {
    private final PollingStationService pollingStationService;

    @GetMapping
    @Operation(summary = "Get all polling stations")
    public ResponseEntity<List<PollingStation>> getPollingStations() {
        return ResponseEntity.ok(pollingStationService.getAllPollingStations());
    }

    @GetMapping("/{pollingStationId}")
    @Operation(summary = "Get polling station by ID")
    public ResponseEntity<PollingStation> getPollingStationById(@PathVariable String pollingStationId) {
        PollingStation pollingStation = pollingStationService.getPollingStationById(pollingStationId);
        if (pollingStation == null) throw new ResourceNotFoundException("Polling station niet gevonden: " + pollingStationId);
        return ResponseEntity.ok(pollingStation);
    }
}
