package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.service.IConstituencyService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/constituencies", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Constituency", description = "Endpoints related to constituencies")
public class ConstituencyController {
    private final IConstituencyService constituencyService;

    @GetMapping
    public ResponseEntity<List<Constituency>> getConstituencies() {
        return ResponseEntity.ok(constituencyService.getAllConstituencies());
    }

    @GetMapping("/{constituencyId}")
    public ResponseEntity<Constituency> getConstituencyById(@PathVariable String constituencyId) {
        return ResponseEntity.ok(constituencyService.getConstituencyById(constituencyId));
    }
}
