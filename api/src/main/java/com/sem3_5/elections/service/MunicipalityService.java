package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Municipality;

/**
 * Service interface defining municipality business operations.
 */
public interface MunicipalityService {

    /**
     * Returns all municipalities in the database.
     *
     * @return list of all municipalities
     */
    List<Municipality> getAllMunicipalities();

    /**
     * Returns the municipality with the given identifier, or {@code null} if not found.
     *
     * @param municipalityId the municipality identifier
     * @return matching municipality, or {@code null}
     */
    Municipality getMunicipalityById(String municipalityId);

}
