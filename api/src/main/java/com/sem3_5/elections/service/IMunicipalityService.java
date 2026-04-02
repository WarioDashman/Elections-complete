package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Municipality;

public interface IMunicipalityService {

    List<Municipality> getAllMunicipalities();

    Municipality getMunicipalityById(String municipalityId);
    
}
