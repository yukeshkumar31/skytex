package com.skytex.service;

import com.skytex.controller.CreatePaavuCutRequest;
import com.skytex.controller.PaavuMetersSummaryResponse;
import com.skytex.entity.Paavu;
import com.skytex.entity.PaavuCut;
import com.skytex.repository.PaavuCutRepository;
import com.skytex.repository.PaavuRepository;
import com.skytex.repository.RollRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class PaavuCutService {

    private static final Logger log = LoggerFactory.getLogger(PaavuCutService.class);

    private final PaavuRepository paavuRepository;
    private final PaavuCutRepository paavuCutRepository;
    private final RollRepository rollRepository;
    private final RollEventService rollEventService;

    public PaavuCutService(
            PaavuRepository paavuRepository,
            PaavuCutRepository paavuCutRepository,
            RollRepository rollRepository,
            RollEventService rollEventService) {
        this.paavuRepository = paavuRepository;
        this.paavuCutRepository = paavuCutRepository;
        this.rollRepository = rollRepository;
        this.rollEventService = rollEventService;
    }

    public PaavuMetersSummaryResponse getMetersSummary(Long paavuId) {
        Paavu paavu = requirePaavu(paavuId);
        return toSummary(paavu);
    }

    public List<PaavuCut> listCuts(Long paavuId) {
        requirePaavu(paavuId);
        return paavuCutRepository.findByPaavuIdOrderByCreatedAtDescIdDesc(paavuId);
    }

    @Transactional
    public PaavuCut recordCut(Long paavuId, CreatePaavuCutRequest request) {
        Paavu paavu = requirePaavu(paavuId);
        if (request.getMeters() == null || request.getMeters().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cut meters must be greater than zero.");
        }
        BigDecimal cutCost = request.getCutCost() == null ? BigDecimal.ZERO : request.getCutCost();
        if (cutCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cut cost cannot be negative.");
        }

        BigDecimal produced = rollRepository.sumMetersByPaavuId(paavuId);
        BigDecimal alreadyCut = paavuCutRepository.sumMetersByPaavuId(paavuId);
        BigDecimal remaining = produced.subtract(alreadyCut);
        if (request.getMeters().compareTo(remaining) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cut of " + request.getMeters() + " m exceeds remaining billable meters (" + remaining + " m).");
        }

        PaavuCut cut = new PaavuCut();
        cut.setPaavuId(paavuId);
        cut.setMeters(request.getMeters());
        cut.setCutCost(cutCost);
        cut.setReason(StringUtils.hasText(request.getReason()) ? request.getReason().trim() : null);
        if (StringUtils.hasText(request.getDesignNumber())) {
            cut.setDesignNumber(request.getDesignNumber().trim());
        } else {
            cut.setDesignNumber(paavu.getWeftDesignNumber());
        }
        cut.setCreatedAt(Instant.now());
        PaavuCut saved = paavuCutRepository.save(cut);

        BigDecimal billable = produced.subtract(alreadyCut).subtract(saved.getMeters());
        rollEventService.logPaavuEvent(
                RollEventService.PAAVU_CUT,
                paavu.getPaavuCode(),
                paavu.getId(),
                "Inspection cut on " + paavu.getPaavuCode() + " — "
                        + saved.getMeters() + " m cut"
                        + (saved.getCutCost().compareTo(BigDecimal.ZERO) > 0
                        ? " (cut cost " + saved.getCutCost() + ")"
                        : "")
                        + "; billable now " + billable + " m");
        log.info("Paavu cut recorded on {}: {} m cost {}", paavu.getPaavuCode(), saved.getMeters(), saved.getCutCost());
        return saved;
    }

    private PaavuMetersSummaryResponse toSummary(Paavu paavu) {
        Long paavuId = paavu.getId();
        BigDecimal produced = rollRepository.sumMetersByPaavuId(paavuId);
        BigDecimal delivered = rollRepository.sumDeliveredMetersByPaavuId(paavuId);
        BigDecimal cutMeters = paavuCutRepository.sumMetersByPaavuId(paavuId);
        BigDecimal cutCost = paavuCutRepository.sumCutCostByPaavuId(paavuId);
        BigDecimal billable = produced.subtract(cutMeters);
        if (billable.compareTo(BigDecimal.ZERO) < 0) {
            billable = BigDecimal.ZERO;
        }

        PaavuMetersSummaryResponse summary = new PaavuMetersSummaryResponse();
        summary.setPaavuId(paavuId);
        summary.setPaavuCode(paavu.getPaavuCode());
        summary.setCustomerName(paavu.getCustomerName());
        summary.setStatus(paavu.getStatus());
        summary.setOrderedMeters(paavu.getOrderMeters());
        summary.setProducedMeters(produced);
        summary.setDeliveredMeters(delivered);
        summary.setCutMeters(cutMeters);
        summary.setBillableMeters(billable);
        summary.setCutCostTotal(cutCost);
        summary.setCuts(paavuCutRepository.findByPaavuIdOrderByCreatedAtDescIdDesc(paavuId));
        return summary;
    }

    private Paavu requirePaavu(Long paavuId) {
        return paavuRepository.findById(paavuId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paavu not found."));
    }
}
