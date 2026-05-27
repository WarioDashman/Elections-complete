package com.sem3_5.elections.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstituencyServiceImpl implements ConstituencyService {
    private final ConstituencyRepository constituencyRepository;

    private static final Logger logger =
            LoggerFactory.getLogger(ConstituencyServiceImpl.class);

    @Override
    public List<Constituency> getAllConstituencies() {
        logger.info("Fetching all constituencies");

        List<Constituency> constituencies =
                constituencyRepository.findAll();

        logger.debug("Retrieved {} constituencies",
                constituencies.size());

        return constituencies;
    }

    @Override
    public List<Constituency> getByElectionId(String electionId) {
        logger.info("Fetching constituencies for election: {}",
                electionId);

        List<Constituency> constituencies =
                constituencyRepository.findByElectionId(electionId);

        logger.debug("Retrieved {} constituencies for election {}",
                constituencies.size(),
                electionId);

        return constituencies;
    }

    @Override
    public Constituency getConstituencyById(Long constituencyId) {
        logger.info("Fetching constituency with ID: {}",
                constituencyId);

        Constituency constituency =
                constituencyRepository.findById(constituencyId)
                        .orElse(null);

        if (constituency == null) {

            logger.warn("No constituency found with ID: {}",
                    constituencyId);

        } else {

            logger.debug("Successfully retrieved constituency: {}",
                    constituency.getName());
        }

        return constituency;
    }
}
