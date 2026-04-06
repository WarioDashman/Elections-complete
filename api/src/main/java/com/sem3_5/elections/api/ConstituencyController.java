package com.sem3_5.elections.api;

import java.util.List;

import org.springframework.http.MediaType;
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
    public List<Constituency> getConstituencies() {
        return constituencyService.getAllConstituencies();
    }

    @GetMapping("/{constituencyId}")
    public Constituency getConstituencyById(@PathVariable String constituencyId) {
        return constituencyService.getConstituencyById(constituencyId);
    }
}
