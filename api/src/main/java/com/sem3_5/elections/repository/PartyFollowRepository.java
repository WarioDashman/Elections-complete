package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.PartyFollow;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for PartyFollow persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class PartyFollowRepository extends EntityRepository<PartyFollow> {

    public PartyFollowRepository() {
        super(PartyFollow.class);
    }

    /**
     * Returns all party-follow records for the given account.
     *
     * @param accountId the account's UUID
     * @return list of PartyFollow records
     */
    public List<PartyFollow> findByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT f FROM PartyFollow f WHERE f.account.id = :accountId", PartyFollow.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    /**
     * Returns the account IDs of all accounts that follow the given party.
     *
     * @param partyId the party's database ID
     * @return list of follower account UUIDs
     */
    public List<UUID> findFollowersByPartyId(Long partyId) {
        return entityManager.createQuery(
                "SELECT f.account.id FROM PartyFollow f WHERE f.party.id = :partyId", UUID.class)
                .setParameter("partyId", partyId)
                .getResultList();
    }

    /**
     * Returns the PartyFollow record for the given account and party, or {@code null} if not found.
     *
     * @param accountId the account's UUID
     * @param partyId   the party's database ID
     * @return PartyFollow record, or {@code null}
     */
    public PartyFollow findByAccountIdAndPartyId(UUID accountId, Long partyId) {
        return entityManager.createQuery(
                "SELECT f FROM PartyFollow f WHERE f.account.id = :accountId AND f.party.id = :partyId",
                PartyFollow.class)
                .setParameter("accountId", accountId)
                .setParameter("partyId", partyId)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns {@code true} if the given account is following the given party.
     *
     * @param accountId the account's UUID
     * @param partyId   the party's database ID
     * @return {@code true} if a follow record exists
     */
    public boolean existsByAccountIdAndPartyId(UUID accountId, Long partyId) {
        return entityManager.createQuery(
                "SELECT COUNT(f) FROM PartyFollow f WHERE f.account.id = :accountId AND f.party.id = :partyId",
                Long.class)
                .setParameter("accountId", accountId)
                .setParameter("partyId", partyId)
                .getSingleResult() > 0;
    }

    /**
     * Deletes the follow record for the given account and party.
     *
     * @param accountId the account's UUID
     * @param partyId   the party's database ID
     */
    public void deleteByAccountIdAndPartyId(UUID accountId, Long partyId) {
        entityManager.createQuery(
                "DELETE FROM PartyFollow f WHERE f.account.id = :accountId AND f.party.id = :partyId")
                .setParameter("accountId", accountId)
                .setParameter("partyId", partyId)
                .executeUpdate();
    }
}
