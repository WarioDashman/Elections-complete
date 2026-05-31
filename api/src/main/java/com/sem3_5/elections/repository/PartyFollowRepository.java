package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.PartyFollow;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Repository for PartyFollow persistence, providing JPQL query methods.
 */
/**
 * Repository for PartyFollow persistence, providing JPQL query methods.
 */
@Repository
@Transactional
public class PartyFollowRepository extends EntityRepository<PartyFollow> {

    public PartyFollowRepository() {
        super(PartyFollow.class);
    }

    public List<PartyFollow> findByAccountId(UUID accountId) {
        return entityManager.createQuery(
                "SELECT f FROM PartyFollow f WHERE f.account.id = :accountId", PartyFollow.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    public List<UUID> findFollowersByPartyId(Long partyId) {
        return entityManager.createQuery(
                "SELECT f.account.id FROM PartyFollow f WHERE f.party.id = :partyId", UUID.class)
                .setParameter("partyId", partyId)
                .getResultList();
    }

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

    public boolean existsByAccountIdAndPartyId(UUID accountId, Long partyId) {
        return entityManager.createQuery(
                "SELECT COUNT(f) FROM PartyFollow f WHERE f.account.id = :accountId AND f.party.id = :partyId",
                Long.class)
                .setParameter("accountId", accountId)
                .setParameter("partyId", partyId)
                .getSingleResult() > 0;
    }

    public void deleteByAccountIdAndPartyId(UUID accountId, Long partyId) {
        entityManager.createQuery(
                "DELETE FROM PartyFollow f WHERE f.account.id = :accountId AND f.party.id = :partyId")
                .setParameter("accountId", accountId)
                .setParameter("partyId", partyId)
                .executeUpdate();
    }
}
