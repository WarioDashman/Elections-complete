package com.sem3_5.elections.service;

import com.sem3_5.elections.dto.TkPersonProfileResponse;

public interface TweedeKamerPersonService {
    TkPersonProfileResponse getProfile(String firstName, String lastName);
}
