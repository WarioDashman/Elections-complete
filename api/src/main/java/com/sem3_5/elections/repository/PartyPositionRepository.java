package com.sem3_5.elections.repository;

import com.sem3_5.elections.model.PartyPosition;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class PartyPositionRepository extends EntityRepository<PartyPosition> {
    public PartyPositionRepository() {
        super(PartyPosition.class);
    }
}
