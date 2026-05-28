package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.DebateResponse;
import com.sem3_5.elections.service.DebateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing debate endpoints.
 * 
 * @author Ali Bahadur
 */
@RestController
@RequestMapping("/debates")
@RequiredArgsConstructor
@Tag(name = "Debates", description = "Upcoming Tweede Kamer debates fetched from tweedekamer.nl")
public class DebateController {

    private final DebateService debateService;

    @GetMapping
    @Operation(summary = "Get upcoming Tweede Kamer debates")
    public ResponseEntity<List<DebateResponse>> getUpcomingDebates() {
        return ResponseEntity.ok(debateService.getUpcomingDebates());
    }
}
