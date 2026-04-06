package com.sem3_5.elections.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sem3_5.elections.model.Constituency;
import com.sem3_5.elections.repository.ConstituencyRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ConstituencyService implements IConstituencyService {
    private final ConstituencyRepository constituencyRepository;

    @Override
    public List<Constituency> getAllConstituencies() {
        List<Constituency> constituencies = constituencyRepository.findAll();
        if (constituencies == null) {
            return null;
        }
        return constituencies;
    }

    @Override
    public Constituency getConstituencyById(String constituencyId) {
        Constituency constituency = constituencyRepository.findById(constituencyId);
        if (constituency == null) {
            return null;
        }
        return constituency;
    }
}
