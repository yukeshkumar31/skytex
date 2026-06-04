package com.skytex.service;

import com.skytex.entity.Roll;
import com.skytex.repository.RollRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RollService {

    private final RollRepository rollRepository;

    public RollService(RollRepository rollRepository) {
        this.rollRepository = rollRepository;
    }

    public Optional<Roll> findByRollId(String rollId) {
        return rollRepository.findById(rollId);
    }
}
