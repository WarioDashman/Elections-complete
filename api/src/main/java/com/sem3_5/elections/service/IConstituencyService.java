package com.sem3_5.elections.service;

import java.util.List;

import com.sem3_5.elections.model.Constituency;

public interface IConstituencyService {

    List<Constituency> getAllConstituencies();

    Constituency getConstituencyById(String constituencyId);

}
