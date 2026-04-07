package com.sem3_5.elections.api;

import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.service.DutchElectionService;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * A controller that is responsible for handling Election related requests.
 */
@RestController
@RequestMapping("elections")
public class ElectionController {
    private final DutchElectionService electionService;

    public ElectionController(DutchElectionService electionService) {
        this.electionService = electionService;
    }

    /**
     * Returns a list which holds, per election, the high-level data, like election-id, election date and so on.
     * @return per election the high-level data.
     */
    @GetMapping
    public Collection<Election> getElections() {
        return electionService.getElections();
    }

    /**
     * Returns for a specific election the high-level data, like election-id, election date and so on.
     * @param electionId the election-id for which the high-level data is being requested.
     * @return the high-level data.
     */
    @GetMapping("{electionId}")
    public Election getElection(@PathVariable String electionId) {
        Election election = electionService.getElection(electionId);

        if (election == null) {
            // Automatically load it if not present
            election = electionService.readResults(electionId, electionId);
        }

        if (election == null) {
            throw new RuntimeException("Election not found: " + electionId);
        }

        return election;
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
    public Election readResults(@PathVariable String electionId, @RequestParam(required = false) String folderName) {
        if (folderName == null) {
            return electionService.readResults(electionId, electionId);
        } else {
            return electionService.readResults(electionId, folderName);
        }
    }
}
