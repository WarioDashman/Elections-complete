package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.TkPersonProfileResponse;

/**
 * Service interface defining Tweede Kamer person profile lookup operations.
 */
public interface TweedeKamerPersonService {
    TkPersonProfileResponse getProfile(String firstName, String lastName);
}
