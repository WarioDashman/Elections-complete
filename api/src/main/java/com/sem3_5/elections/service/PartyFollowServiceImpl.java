package com.sem3_5.elections.service;

import com.sem3_5.elections.model.Account;
import com.sem3_5.elections.model.Election;
import com.sem3_5.elections.model.Party;
import com.sem3_5.elections.model.PartyFollow;
import com.sem3_5.elections.repository.AccountRepository;
import com.sem3_5.elections.repository.ElectionRepository;
import com.sem3_5.elections.repository.PartyFollowRepository;
import com.sem3_5.elections.repository.PartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of {@link PartyFollowService} providing party follow business logic.
 */
/**
 * Implementation of {@link PartyFollowService} providing PartyFollow business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PartyFollowServiceImpl implements PartyFollowService {

    private final PartyFollowRepository partyFollowRepository;
    private final AccountRepository accountRepository;
    private final PartyRepository partyRepository;
    private final ElectionRepository electionRepository;

    public void follow(UUID accountId, Long partyId, String electionId) {
        if (partyFollowRepository.existsByAccountIdAndPartyId(accountId, partyId)) return;
        Account account = accountRepository.findById(accountId.toString());
        Party party = partyRepository.findByLongId(partyId);
        Election election = electionRepository.findById(electionId);
        partyFollowRepository.save(new PartyFollow(account, party, election));
    }

    public void unfollow(UUID accountId, Long partyId) {
        partyFollowRepository.deleteByAccountIdAndPartyId(accountId, partyId);
    }

    public boolean isFollowing(UUID accountId, Long partyId) {
        return partyFollowRepository.existsByAccountIdAndPartyId(accountId, partyId);
    }

    public List<Long> getFollowedPartyIds(UUID accountId) {
        return partyFollowRepository.findByAccountId(accountId).stream()
                .map(pf -> pf.getParty().getId())
                .toList();
    }

    public List<UUID> getFollowers(Long partyId) {
        return partyFollowRepository.findFollowersByPartyId(partyId);
    }
}
