package com.sem3_5.elections.service;

import com.sem3_5.elections.model.PartyFollow;
import com.sem3_5.elections.repository.PartyFollowRepository;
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

    public void follow(UUID accountId, Long partyId, String electionId) {
        if (partyFollowRepository.existsByAccountIdAndPartyId(accountId, partyId)) return;
        partyFollowRepository.save(new PartyFollow(accountId, partyId, electionId));
    }

    public void unfollow(UUID accountId, Long partyId) {
        partyFollowRepository.deleteByAccountIdAndPartyId(accountId, partyId);
    }

    public boolean isFollowing(UUID accountId, Long partyId) {
        return partyFollowRepository.existsByAccountIdAndPartyId(accountId, partyId);
    }

    public List<Long> getFollowedPartyIds(UUID accountId) {
        return partyFollowRepository.findByAccountId(accountId).stream()
                .map(PartyFollow::getPartyId)
                .toList();
    }

    public List<UUID> getFollowers(Long partyId) {
        return partyFollowRepository.findFollowersByPartyId(partyId);
    }
}
