package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Municipality;

/**
 * Service interface defining municipality business operations.
 */
public interface MunicipalityService {

    List<Municipality> getAllMunicipalities();

    Municipality getMunicipalityById(String municipalityId);
    
}
