package com.skytex.service;

import com.skytex.controller.CreateRollRequest;
import com.skytex.entity.Loom;
import com.skytex.entity.Paavu;
import com.skytex.entity.Roll;
import com.skytex.entity.RollIdSequence;
import com.skytex.repository.LoomRepository;
import com.skytex.repository.PaavuRepository;
import com.skytex.repository.RollIdSequenceRepository;
import com.skytex.repository.RollRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class RollService {

    private static final Logger log = LoggerFactory.getLogger(RollService.class);

    private final RollRepository rollRepository;
    private final RollEventService rollEventService;
    private final LoomRepository loomRepository;
    private final PaavuRepository paavuRepository;
    private final RollIdSequenceRepository rollIdSequenceRepository;

    public RollService(
            RollRepository rollRepository,
            RollEventService rollEventService,
            LoomRepository loomRepository,
            PaavuRepository paavuRepository,
            RollIdSequenceRepository rollIdSequenceRepository) {
        this.rollRepository = rollRepository;
        this.rollEventService = rollEventService;
        this.loomRepository = loomRepository;
        this.paavuRepository = paavuRepository;
        this.rollIdSequenceRepository = rollIdSequenceRepository;
    }

    public Optional<Roll> findByRollId(String rollId) {
        return rollRepository.findById(rollId);
    }

    public List<Roll> list(String status) {
        if (StringUtils.hasText(status)) {
            return rollRepository.findByStatusOrderByRollIdAsc(status.trim().toUpperCase());
        }
        return rollRepository.findAll();
    }

    public String peekNextRollId() {
        return rollIdSequenceRepository.findById(1L)
                .map(RollIdSequence::getNextValue)
                .map(RollService::formatRollId)
                .orElse("ROLL-001");
    }

    @Transactional
    public Roll createRoll(CreateRollRequest request) {
        if (request.getMeters() == null || request.getMeters().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meters produced is required.");
        }

        Loom loom = resolveLoom(request);
        if (loom.getCurrentPaavuId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No paavu is loaded on this loom.");
        }
        Paavu paavu = paavuRepository.findById(loom.getCurrentPaavuId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loaded paavu was not found."));

        boolean firstPiece = rollRepository.countByPaavuId(paavu.getId()) == 0;
        if (firstPiece && !Boolean.TRUE.equals(request.getFirstPieceChecked())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "First piece: confirm warp and weft match the design before saving.");
        }

        Roll roll = new Roll();
        roll.setRollId(nextRollId());
        roll.setJobId(paavu.getId());
        roll.setPaavuId(paavu.getId());
        roll.setMeters(request.getMeters());
        roll.setStatus("PRODUCED");
        roll.setLoomNumber(loom.getLoomNumber());
        roll.setDesignNumber(paavu.getWeftDesignNumber());
        roll.setWeftDesignNumber(paavu.getWeftDesignNumber());
        roll.setDobbyDesignNumber(paavu.getDobbyDesignNumber());
        roll.setClothImageUrl(paavu.getClothImageUrl());
        roll.setCustomerId(paavu.getCustomerId());
        roll.setCustomerName(paavu.getCustomerName());
        roll.setFirstPiece(firstPiece);

        Roll saved = rollRepository.save(roll);

        if (firstPiece || Paavu.MOUNTED.equals(paavu.getStatus()) || Paavu.KNOTTING.equals(paavu.getStatus())) {
            paavu.setStatus(Paavu.RUNNING);
            paavuRepository.save(paavu);
        }

        rollEventService.logProductionCreated(saved);
        log.info(
                "Roll created: {}{} — {} m on loom {} / paavu {} / weft {} for {}",
                saved.getRollId(),
                firstPiece ? " (first piece)" : "",
                saved.getMeters(),
                saved.getLoomNumber(),
                paavu.getPaavuCode(),
                saved.getWeftDesignNumber(),
                saved.getCustomerName());
        return saved;
    }

    public Optional<Roll> updateStatus(String rollId, String status) {
        return rollRepository.findById(rollId).map(roll -> {
            String previousStatus = roll.getStatus();
            roll.setStatus(status);
            Roll saved = rollRepository.save(roll);
            rollEventService.logStatusUpdated(saved, previousStatus);
            if ("DELIVERED".equalsIgnoreCase(saved.getStatus())) {
                log.info(
                        "Delivery confirmed for roll {} — {} m (job {}) to {}",
                        saved.getRollId(),
                        saved.getMeters(),
                        saved.getJobId(),
                        saved.getCustomerName());
            } else {
                log.info(
                        "Roll {} status changed from {} to {}",
                        saved.getRollId(),
                        previousStatus,
                        saved.getStatus());
            }
            return saved;
        });
    }

    public static String formatRollId(long sequence) {
        return String.format("ROLL-%03d", sequence);
    }

    private Loom resolveLoom(CreateRollRequest request) {
        boolean hasLoom = StringUtils.hasText(request.getLoomNumber());
        boolean hasDesign = StringUtils.hasText(request.getDesignNumber());

        if (!hasLoom && !hasDesign) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select a loom or a design.");
        }

        if (hasLoom) {
            Loom loom = loomRepository.findById(request.getLoomNumber().trim())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loom not found."));
            if (hasDesign) {
                Paavu paavu = loom.getCurrentPaavuId() == null
                        ? null
                        : paavuRepository.findById(loom.getCurrentPaavuId()).orElse(null);
                if (paavu == null || !matchesDesign(paavu, request.getDesignNumber().trim())) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Design " + request.getDesignNumber() + " is not loaded on loom " + loom.getLoomNumber() + ".");
                }
            }
            return loom;
        }

        String designNumber = request.getDesignNumber().trim();
        return loomRepository.findAll().stream()
                .filter(loom -> loom.getCurrentPaavuId() != null)
                .filter(loom -> paavuRepository.findById(loom.getCurrentPaavuId())
                        .map(paavu -> matchesDesign(paavu, designNumber))
                        .orElse(false))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Design " + designNumber + " is not loaded on any loom."));
    }

    private boolean matchesDesign(Paavu paavu, String designNumber) {
        return designNumber.equalsIgnoreCase(paavu.getWeftDesignNumber())
                || designNumber.equalsIgnoreCase(paavu.getDobbyDesignNumber());
    }

    private String nextRollId() {
        RollIdSequence sequence = rollIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Roll ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        rollIdSequenceRepository.save(sequence);
        return formatRollId(value);
    }
}
