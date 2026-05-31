package com.sem3_5.elections.api;

import com.sem3_5.elections.dto.CandidateDetailResponse;
import com.sem3_5.elections.dto.CandidateResponse;
import com.sem3_5.elections.exceptions.ResourceNotFoundException;
import com.sem3_5.elections.mapper.CandidateMapper;
import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.service.CandidateWikidataService;
import com.sem3_5.elections.service.CandidateService;
import com.sem3_5.elections.service.WikidataCandidateInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing candidate endpoints.
 * 
 * @author Glidden Walle
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("elections/{electionId}")
@Tag(name = "Candidates", description = "Endpoints for retrieving candidates per party and election")
public class CandidateController {
    private final CandidateMapper candidateMapper;
    private final CandidateService candidateService;
    private final CandidateRepository candidateRepository;
    private final CandidateWikidataService candidateWikidataService;

    @GetMapping("/candidates")
    @Operation(summary = "Get all candidates for an election")
    public ResponseEntity<List<CandidateResponse>> getAllCandidates(@PathVariable String electionId) {
        return ResponseEntity.ok(candidateMapper.toResponseList(candidateService.getAllCandidates()));
    }

    @GetMapping("/candidates/{candidateId}")
    @Operation(summary = "Get a single candidate enriched with Wikidata information")
    public ResponseEntity<CandidateDetailResponse> getCandidateDetail(
            @PathVariable String electionId,
            @PathVariable Long candidateId) {

        Candidate candidate = candidateService.getCandidateById(candidateId);
        if (candidate == null) {
            throw new ResourceNotFoundException("Candidate not found: " + candidateId);
        }

        WikidataCandidateInfo wiki = candidateWikidataService.getCandidateInfo(
                candidate.getFirstName(), candidate.getLastName());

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

    @GetMapping("parties/{partyId}/candidates")
    @Operation(summary = "Get all candidates for a party in an election")
    public ResponseEntity<List<CandidateResponse>> getCandidates(@PathVariable String electionId, @PathVariable String partyId) {
        return ResponseEntity.ok(candidateMapper.toResponseList(
                candidateRepository.findByElectionIdAndPartyName(electionId, partyId)));
    }
}
