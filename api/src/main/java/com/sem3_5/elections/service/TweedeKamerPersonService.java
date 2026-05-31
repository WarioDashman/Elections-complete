package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.TkPersonProfileResponse;

/**
 * Service interface defining Tweede Kamer person profile lookup operations.
 */
public interface TweedeKamerPersonService {

    /**
     * Returns the Tweede Kamer profile for the MP with the given name,
     * including committee memberships and side positions (nevenfuncties).
     * Returns {@code null} if no matching MP is found.
     *
     * @param firstName the MP's first name
     * @param lastName  the MP's last name
     * @return the MP's profile, or {@code null} if not found
     */
    TkPersonProfileResponse getProfile(String firstName, String lastName);
}
