package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sem3_5.elections.model.Municipality;
import com.sem3_5.elections.repository.MunicipalityRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class MunicipalityService implements IMunicipalityService {
    private final MunicipalityRepository municipalityRepository;
    private final DutchElectionService election;


    @Override
    public List<Municipality> getAllMunicipalities() {
        List<Municipality> municipalities = municipalityRepository.findAll();
        if (municipalities == null) {
            return null;
        }
        return municipalities;
    }

    @Override
    public Municipality getMunicipalityById(String municipalityId) {
        Municipality municipality = municipalityRepository.findById(municipalityId);
        if (municipality == null) {
            return null;
        }
        return municipality;
    }
}
