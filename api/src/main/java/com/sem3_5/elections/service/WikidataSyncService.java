package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Candidate;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.repository.CandidateRepository;
import com.sem3_5.elections.repository.PartyRepository;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * One-time sync service that fetches Wikidata/Wikipedia enrichment data and
 * stores it directly on the Party and Candidate models.
 *
 * Trigger via POST /admin/sync-wikidata — runs in the background so the
 * request returns immediately. Already-populated fields are skipped.
 */
@Service
@RequiredArgsConstructor
public class WikidataSyncService {

    private static final Logger log = LoggerFactory.getLogger(WikidataSyncService.class);

    private final WikidataService wikidataService;
    private final PartyRepository partyRepository;
    private final CandidateRepository candidateRepository;

    private final AtomicBoolean running = new AtomicBoolean(false);

    /** @return true if a sync is currently running */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * Starts the sync in a background thread.
     *
     * @param partyDelayMs     pause between party API calls (ms)
     * @param candidateDelayMs pause between candidate API calls (ms)
     */
    public void startSync(long partyDelayMs, long candidateDelayMs) {
        if (!running.compareAndSet(false, true)) {
            log.warn("Wikidata sync already running — ignoring new request");
            return;
        }
        Thread.ofVirtual().name("wikidata-sync").start(() -> {
            try {
                syncParties(partyDelayMs);
                syncCandidates(candidateDelayMs);
                log.info("Wikidata sync completed successfully");
            } catch (Exception e) {
                log.error("Wikidata sync failed", e);
            } finally {
                running.set(false);
            }
        });
    }

    // ── Parties ───────────────────────────────────────────────────────────────

    @Transactional
    public void syncParties(long delayMs) {
        List<Party> parties = partyRepository.findAll();
        log.info("Syncing Wikidata data for {} parties (delay={}ms)…", parties.size(), delayMs);

        int updated = 0;
        for (Party party : parties) {
            // Skip if already populated
            if (party.getLogoUrl() != null) continue;

            try {
                WikidataPartyInfo info = wikidataService.getPartyInfo(party.getName());
                if (info != null) {
                    applyPartyInfo(party, info);
                    partyRepository.save(party);
                    updated++;
                    log.info("[Party] Synced: {}", party.getName());
                }
                if (delayMs > 0) Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("[Party] Failed to sync {}: {}", party.getName(), e.getMessage());
            }
        }
        log.info("Party sync done — {} / {} updated", updated, parties.size());
    }

    // ── Candidates ────────────────────────────────────────────────────────────

    @Transactional
    public void syncCandidates(long delayMs) {
        List<Candidate> candidates = candidateRepository.findAll();
        log.info("Syncing Wikidata data for {} candidates (delay={}ms)…", candidates.size(), delayMs);

        int updated = 0;
        for (Candidate candidate : candidates) {
            // Skip if already populated
            if (candidate.getImageUrl() != null) continue;

            String prefix = candidate.getNamePrefix();
            String fullLastName = (prefix != null && !prefix.isBlank())
                    ? prefix + " " + candidate.getLastName()
                    : candidate.getLastName();
            try {
                WikidataCandidateInfo info = wikidataService.getCandidateInfo(
                        candidate.getFirstName(), fullLastName);

                if (info != null) {
                    applyCandidateInfo(candidate, info);
                    candidateRepository.save(candidate);
                    updated++;
                    log.info("[Candidate] Synced: {} {}", candidate.getFirstName(), fullLastName);
                }
                if (delayMs > 0) Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.warn("[Candidate] Failed to sync {} {}: {}",
                        candidate.getFirstName(), fullLastName, e.getMessage());
            }
        }
        log.info("Candidate sync done — {} / {} updated", updated, candidates.size());
    }

    // ── Field mapping ─────────────────────────────────────────────────────────

    private void applyPartyInfo(Party party, WikidataPartyInfo info) {
        if (info.logoUrl()           != null) party.setLogoUrl(info.logoUrl());
        if (info.websiteUrl()        != null) party.setWebsiteUrl(info.websiteUrl());
        if (info.description()       != null) party.setDescription(info.description());
        if (info.ideologies()        != null && !info.ideologies().isEmpty()) party.setIdeologies(info.ideologies());
        if (info.politicalPosition() != null) party.setPoliticalPosition(info.politicalPosition());
        if (info.foundingYear()      != null) party.setFoundingYear(info.foundingYear());
        if (info.leader()            != null) party.setLeader(info.leader());
        if (info.headquarters()      != null) party.setHeadquarters(info.headquarters());
        if (info.historyText()       != null) party.setHistoryText(info.historyText());
        if (info.wikipediaUrl()      != null) party.setWikipediaUrl(info.wikipediaUrl());
    }

    private void applyCandidateInfo(Candidate candidate, WikidataCandidateInfo info) {
        if (info.description()    != null) candidate.setDescription(info.description());
        if (info.birthDate()      != null) candidate.setBirthDate(info.birthDate());
        if (info.birthPlace()     != null) candidate.setBirthPlace(info.birthPlace());
        if (info.nationality()    != null) candidate.setNationality(info.nationality());
        if (info.party()          != null) candidate.setWikidataParty(info.party());
        if (info.partyStartYear() != null) candidate.setPartyStartYear(info.partyStartYear());
        if (info.occupations()    != null && !info.occupations().isEmpty())    candidate.setOccupations(info.occupations());
        if (info.positionsHeld()  != null && !info.positionsHeld().isEmpty())  candidate.setPositionsHeld(info.positionsHeld());
        if (info.imageUrl()       != null) candidate.setImageUrl(info.imageUrl());
        if (info.wikipediaTitle() != null) candidate.setWikipediaTitle(info.wikipediaTitle());
        if (info.educatedAt()     != null && !info.educatedAt().isEmpty())     candidate.setEducatedAt(info.educatedAt());
        if (info.twitterHandle()  != null) candidate.setTwitterHandle(info.twitterHandle());
        if (info.notableWorks()   != null && !info.notableWorks().isEmpty())   candidate.setNotableWorks(info.notableWorks());
        if (info.awards()         != null && !info.awards().isEmpty())         candidate.setAwards(info.awards());
        if (info.spouse()         != null) candidate.setSpouse(info.spouse());
        if (info.languages()      != null && !info.languages().isEmpty())      candidate.setLanguages(info.languages());
        if (info.religion()       != null) candidate.setReligion(info.religion());
        if (info.ethnicity()      != null) candidate.setEthnicity(info.ethnicity());
        if (info.height()         != null) candidate.setHeight(info.height());
        if (info.nickname()       != null) candidate.setNickname(info.nickname());
    }
}
