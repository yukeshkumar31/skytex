package com.skytex.service;

import com.skytex.controller.CatalogResponse;
import com.skytex.entity.RollIdSequence;
import com.skytex.repository.CustomerRepository;
import com.skytex.repository.DesignRepository;
import com.skytex.repository.RollIdSequenceRepository;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    private final LoomService loomService;
    private final PaavuService paavuService;
    private final DesignRepository designRepository;
    private final CustomerRepository customerRepository;
    private final ClothImageService clothImageService;
    private final RollIdSequenceRepository rollIdSequenceRepository;

    public CatalogService(
            LoomService loomService,
            PaavuService paavuService,
            DesignRepository designRepository,
            CustomerRepository customerRepository,
            ClothImageService clothImageService,
            RollIdSequenceRepository rollIdSequenceRepository) {
        this.loomService = loomService;
        this.paavuService = paavuService;
        this.designRepository = designRepository;
        this.customerRepository = customerRepository;
        this.clothImageService = clothImageService;
        this.rollIdSequenceRepository = rollIdSequenceRepository;
    }

    public CatalogResponse getCatalog() {
        String nextRollId = rollIdSequenceRepository.findById(1L)
                .map(RollIdSequence::getNextValue)
                .map(RollService::formatRollId)
                .orElse("ROLL-001");

        return new CatalogResponse(
                loomService.list(),
                designRepository.findAll(),
                customerRepository.findAllByOrderByNameAsc(),
                paavuService.listLoadable(),
                clothImageService.list(),
                nextRollId);
    }
}
