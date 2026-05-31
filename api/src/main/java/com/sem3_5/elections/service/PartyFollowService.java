package com.sem3_5.elections.service;

import java.util.List;
import java.util.UUID;

/**
 * Service interface defining party follow business operations.
 */
public interface PartyFollowService {

    /**
     * Creates a follow relationship between the given account and party.
     *
     * @param accountId  the follower account's UUID
     * @param partyId    the party's database ID
     * @param electionId the election the party belongs to
     */
    void follow(UUID accountId, Long partyId, String electionId);

    /**
     * Removes the follow relationship between the given account and party.
     *
     * @param accountId the follower account's UUID
     * @param partyId   the party's database ID
     */
    void unfollow(UUID accountId, Long partyId);

    /**
     * Returns {@code true} if the given account is currently following the given party.
     *
     * @param accountId the account's UUID
     * @param partyId   the party's database ID
     * @return {@code true} if following
     */
    boolean isFollowing(UUID accountId, Long partyId);

    /**
     * Returns the database IDs of all parties followed by the given account.
     *
     * @param accountId the account's UUID
     * @return list of followed party IDs
     */
    List<Long> getFollowedPartyIds(UUID accountId);

    /**
     * Returns the UUIDs of all accounts that follow the given party.
     *
     * @param partyId the party's database ID
     * @return list of follower account UUIDs
     */
    List<UUID> getFollowers(Long partyId);
}
