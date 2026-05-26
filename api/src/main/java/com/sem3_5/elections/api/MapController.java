package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.GeoJsonResponse;
import com.sem3_5.elections.service.IMapService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
public class MapController {

    private final IMapService mapService;

    @GetMapping("/constituencies")
    public GeoJsonResponse getMap() {
        return mapService.getConstituencyMap();
    }
}
