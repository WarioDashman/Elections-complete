package com.sem3_5.elections.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.repository.MunicipalityRepository;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link MunicipalityService} providing municipality business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MunicipalityServiceImpl implements MunicipalityService {
    private static final Logger log = LoggerFactory.getLogger(MunicipalityServiceImpl.class);

    private final MunicipalityRepository municipalityRepository;

    @Override
    public List<Municipality> getAllMunicipalities() {
        log.debug("Fetching all municipalities");
        List<Municipality> result = municipalityRepository.findAll();
        log.info("Fetched {} municipalities", result.size());
        return result;
    }

    @Override
    public Municipality getMunicipalityById(String municipalityId) {
        log.debug("Fetching municipality with id={}", municipalityId);
        Municipality municipality = municipalityRepository.findById(municipalityId);
        if (municipality == null) {
            log.warn("Municipality not found for id={}", municipalityId);
        }
        return municipality;
    }
}
