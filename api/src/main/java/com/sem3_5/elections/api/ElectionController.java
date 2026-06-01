package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.ElectionResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.ElectionMapper;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.service.DutchElectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing endpoints for retrieving and loading elections.
 *
 * <p>Endpoints in this controller allow clients to retrieve a list of all elections or a specific election by ID, as well as load and parse election results from XML files. The POST endpoint for loading election results can be used to process new election data and store it in the database.</p>
 *
 * @author HVA
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("elections")
@Tag(name = "Elections", description = "Endpoints for retrieving and loading elections")
public class ElectionController {
    private final DutchElectionService electionService;
    private final ElectionMapper electionMapper;

    /**
     * Returns a list which holds, per election, the high-level data, like election-id, election date and so on.
     * @return per election the high-level data.
     */
    @GetMapping
    @Operation(summary = "Get all elections")
    public ResponseEntity<List<ElectionResponse>> getElections() {
        return ResponseEntity.ok(electionMapper.toResponseList(electionService.getElections()));
    }

    /**
     * Returns for a specific election the high-level data, like election-id, election date and so on.
     * @param electionId the election-id for which the high-level data is being requested.
     * @return the high-level data.
     */
    @GetMapping("{electionId}")
    @Operation(summary = "Get election by ID")
    public ResponseEntity<ElectionResponse> getElection(@PathVariable String electionId) {
        Election election = electionService.getElection(electionId);

        if (election == null) {
            election = electionService.readResults(electionId, electionId);
        }

        if (election == null) {
            throw new ResourceNotFoundException("Election not found: " + electionId);
        }

        return ResponseEntity.ok(electionMapper.toResponse(election));
    }

    /**
     * Processes the result for a specific election.
     * @param electionId the id of the election, e.g. the value of the Id attribute from the ElectionIdentifier tag.
     * @param folderName the name of the folder that contains the XML result files. If none is provided the value from
     *                   the electionId is used.
     * @return Election if the results have been processed successfully. Please be sure yoy don't output all the data!
     * Just the general data about the election should be sent back to the front-end!<br/>
     * <i>If you want to return something else please feel free to do so!</i>
     */
    @PostMapping("{electionId}")
    @Operation(summary = "Load and parse election results from XML files")
    public ResponseEntity<ElectionResponse> readResults(@PathVariable String electionId, @RequestParam(required = false) String folderName) {
        Election election = folderName == null
                ? electionService.readResults(electionId, electionId)
                : electionService.readResults(electionId, folderName);

        if (election == null) {
            throw new ResourceNotFoundException("Could not load election: " + electionId);
        }

        return ResponseEntity.status(201).body(electionMapper.toResponse(election));
    }
}
