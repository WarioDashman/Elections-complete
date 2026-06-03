package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.CandidateDetailResponse;
import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.CandidateMapper;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.service.CandidateService;
import com.sem3_5.elections.service.WikidataCandidateInfo;
import com.sem3_5.elections.service.WikidataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing candidate endpoints scoped to an election.
 *
 * <p>Candidate detail responses are enriched with live Wikidata information
 * (biography, image, committee memberships, etc.) fetched via {@link WikidataService}.</p>
 * 
 * @author Glidden Walle
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}")
@Tag(name = "Candidates", description = "Endpoints for retrieving candidates per election and party")
public class CandidateController {

    private final CandidateMapper candidateMapper;
    private final CandidateService candidateService;
    private final CandidateRepository candidateRepository;
    private final WikidataService wikidataService;

    /**
     * Returns all candidates for the given election.
     *
     * @param electionId the election identifier (e.g. "TK2023")
     * @return list of candidates
     */
    @GetMapping("/candidates")
    @Operation(summary = "Get all candidates for an election")
    public ResponseEntity<List<CandidateResponse>> getAllCandidates(
            @Parameter(description = "Election identifier, e.g. TK2023") @PathVariable String electionId) {
        return ResponseEntity.ok(candidateMapper.toResponseList(candidateService.getAllCandidates()));
    }

    /**
     * Returns a single candidate enriched with Wikidata information.
     * Returns 404 when the candidate does not exist.
     *
     * @param electionId  the election identifier
     * @param candidateId the candidate's database ID
     * @return enriched candidate detail response
     */
    @GetMapping("/candidates/{candidateId}")
    @Operation(summary = "Get a single candidate enriched with Wikidata information")
    public ResponseEntity<CandidateDetailResponse> getCandidateDetail(
            @Parameter(description = "Election identifier, e.g. TK2023") @PathVariable String electionId,
            @Parameter(description = "Candidate database ID") @PathVariable Long candidateId) {

        Candidate candidate = candidateService.getCandidateById(candidateId);
        if (candidate == null) throw new ResourceNotFoundException("Candidate not found: " + candidateId);

        String prefix = candidate.getNamePrefix();
        String fullLastName = (prefix != null && !prefix.isBlank())
                ? prefix + " " + candidate.getLastName()
                : candidate.getLastName();
        WikidataCandidateInfo wiki = wikidataService.getCandidateInfo(
                candidate.getFirstName(), fullLastName);

        CandidateDetailResponse response = CandidateDetailResponse.builder()
                .id(candidate.getId())
                .electionId(candidate.getElection() != null ? candidate.getElection().getId() : null)
                .listPosition(candidate.getListPosition())
                .partyName(candidate.getParty() != null ? candidate.getParty().getName() : null)
                .initials(candidate.getInitials())
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .gender(candidate.getGender())
                .locality(candidate.getLocality())
                .elected(candidate.isElected())
                .ranking(candidate.getRanking())
                .shortCode(candidate.getShortCode())
                .nationalVotes(candidate.getNationalVotes())
                .description(wiki.description())
                .birthDate(wiki.birthDate())
                .birthPlace(wiki.birthPlace())
                .nationality(wiki.nationality())
                .wikidataParty(wiki.party())
                .partyStartYear(wiki.partyStartYear())
                .occupations(wiki.occupations())
                .positionsHeld(wiki.positionsHeld())
                .imageUrl(wiki.imageUrl())
                .wikipediaTitle(wiki.wikipediaTitle())
                .educatedAt(wiki.educatedAt())
                .twitterHandle(wiki.twitterHandle())
                .notableWorks(wiki.notableWorks())
                .awards(wiki.awards())
                .spouse(wiki.spouse())
                .languages(wiki.languages())
                .religion(wiki.religion())
                .ethnicity(wiki.ethnicity())
                .height(wiki.height())
                .nickname(wiki.nickname())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Returns all candidates for a specific party within an election.
     *
     * @param electionId the election identifier
     * @param partyId    the party name used as identifier (e.g. "D66")
     * @return list of candidates for the party
     */
    @GetMapping("parties/{partyId}/candidates")
    @Operation(summary = "Get all candidates for a party in an election")
    public ResponseEntity<List<CandidateResponse>> getCandidatesByParty(
            @Parameter(description = "Election identifier, e.g. TK2023") @PathVariable String electionId,
            @Parameter(description = "Party name, e.g. D66") @PathVariable String partyId) {
        return ResponseEntity.ok(candidateMapper.toResponseList(
                candidateRepository.findByElectionIdAndPartyName(electionId, partyId)));
    }
}
