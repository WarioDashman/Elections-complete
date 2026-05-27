package com.sem3_5.elections.service;

import java.util.List;
import java.util.UUID;

/**
 * Service interface defining party follow business operations.
 */
public interface PartyFollowService {
    void follow(UUID accountId, Long partyId, String electionId);
    void unfollow(UUID accountId, Long partyId);
    boolean isFollowing(UUID accountId, Long partyId);
    List<Long> getFollowedPartyIds(UUID accountId);
    List<UUID> getFollowers(Long partyId);
}
