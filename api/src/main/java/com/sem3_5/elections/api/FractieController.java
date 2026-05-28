package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.FractieResponse;
import com.sem3_5.elections.service.FractieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing fractie (party group) endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/fracties")
@Tag(name = "Fracties", description = "Live Tweede Kamer party group data")
public class FractieController {

    private final FractieService fractieService;

    @GetMapping
    @Operation(summary = "Get all currently active fracties with live seat counts")
    public ResponseEntity<List<FractieResponse>> getActiveFracties() {
        return ResponseEntity.ok(fractieService.getActiveFracties());
    }
}
