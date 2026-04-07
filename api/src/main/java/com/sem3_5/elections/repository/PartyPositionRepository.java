package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.PartyPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartyPositionRepository extends JpaRepository<PartyPosition, Long> {
}
