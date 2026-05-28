package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.repository.MunicipalityRepository;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link MunicipalityService} providing municipality business logic.
 */
/**
 * Implementation of {@link MunicipalityService} providing Municipality business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MunicipalityServiceImpl implements MunicipalityService {
    private final MunicipalityRepository municipalityRepository;


    @Override
    public List<Municipality> getAllMunicipalities() {
        return municipalityRepository.findAll();
    }

    @Override
    public Municipality getMunicipalityById(String municipalityId) {
        return municipalityRepository.findById(municipalityId);
    }
}
