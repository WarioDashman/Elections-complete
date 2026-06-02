package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link ConstituencyService} providing constituency business logic.
 */
/**
 * Implementation of {@link ConstituencyService} providing Constituency business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstituencyServiceImpl implements ConstituencyService {
    private final ConstituencyRepository constituencyRepository;

    @Override
    public List<Constituency> getAllConstituencies() {
        return constituencyRepository.findAll();
    }

    public List<Constituency> getByElectionId(String electionId, Pageable pageable) {
        return constituencyRepository.findByElectionId(electionId, pageable);
    }

    @Override
    public Constituency getConstituencyById(Long constituencyId) {
        return constituencyRepository.findById(constituencyId)
                .orElse(null);
    }
}
