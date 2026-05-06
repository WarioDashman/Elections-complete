package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstituencyService implements IConstituencyService {
    private final ConstituencyRepository constituencyRepository;

    @Override
    public List<Constituency> getAllConstituencies() {
        return constituencyRepository.findAll();
    }

    @Override
    public Constituency getConstituencyById(String constituencyId) {
        return constituencyRepository.findById(constituencyId);
    }
}
