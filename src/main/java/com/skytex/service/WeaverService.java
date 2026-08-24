package com.skytex.service;

import com.skytex.controller.WeaverRequest;
import com.skytex.entity.Weaver;
import com.skytex.entity.WeaverIdSequence;
import com.skytex.repository.WeaverIdSequenceRepository;
import com.skytex.repository.WeaverRepository;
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
public class WeaverService {

    private static final Logger log = LoggerFactory.getLogger(WeaverService.class);

    private final WeaverRepository weaverRepository;
    private final WeaverIdSequenceRepository weaverIdSequenceRepository;
    private final RollEventService rollEventService;

    public WeaverService(
            WeaverRepository weaverRepository,
            WeaverIdSequenceRepository weaverIdSequenceRepository,
            RollEventService rollEventService) {
        this.weaverRepository = weaverRepository;
        this.weaverIdSequenceRepository = weaverIdSequenceRepository;
        this.rollEventService = rollEventService;
    }

    public List<Weaver> list(boolean activeOnly) {
        return activeOnly
                ? weaverRepository.findByActiveTrueOrderByNameAsc()
                : weaverRepository.findAllByOrderByNameAsc();
    }

    public Weaver get(Long id) {
        return weaverRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Weaver not found."));
    }

    @Transactional
    public Weaver create(WeaverRequest request) {
        String name = requiredName(request);
        String shift = requiredShift(request.getDefaultShift());
        BigDecimal wage = requiredWage(request.getShiftWage());

        long id = nextWeaverId();
        Weaver weaver = new Weaver();
        weaver.setId(id);
        weaver.setWeaverCode(formatWeaverCode(id));
        weaver.setName(name);
        weaver.setPhone(optionalText(request.getPhone()));
        weaver.setDefaultShift(shift);
        weaver.setShiftWage(wage);
        weaver.setActive(request.getActive() == null || request.getActive());
        weaver.setNotes(optionalText(request.getNotes()));
        weaver.setCreatedAt(Instant.now());
        Weaver saved = weaverRepository.save(weaver);

        rollEventService.logPaavuEvent(
                RollEventService.WEAVER_CREATED,
                saved.getWeaverCode(),
                saved.getId(),
                "Weaver " + saved.getName() + " added — " + shift + " shift, wage " + wage);
        log.info("Weaver created: {} ({})", saved.getWeaverCode(), saved.getName());
        return saved;
    }

    @Transactional
    public Weaver update(Long id, WeaverRequest request) {
        Weaver weaver = get(id);
        weaver.setName(requiredName(request));
        weaver.setPhone(optionalText(request.getPhone()));
        weaver.setDefaultShift(requiredShift(request.getDefaultShift()));
        weaver.setShiftWage(requiredWage(request.getShiftWage()));
        if (request.getActive() != null) {
            weaver.setActive(request.getActive());
        }
        weaver.setNotes(optionalText(request.getNotes()));
        Weaver saved = weaverRepository.save(weaver);

        rollEventService.logPaavuEvent(
                RollEventService.WEAVER_UPDATED,
                saved.getWeaverCode(),
                saved.getId(),
                "Weaver " + saved.getName() + " updated");
        return saved;
    }

    public static String formatWeaverCode(long id) {
        return String.format("WVR-%03d", id);
    }

    private long nextWeaverId() {
        WeaverIdSequence sequence = weaverIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Weaver ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        weaverIdSequenceRepository.save(sequence);
        return value;
    }

    private String requiredName(WeaverRequest request) {
        if (request == null || !StringUtils.hasText(request.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Weaver name is required.");
        }
        return request.getName().trim();
    }

    private String requiredShift(String shift) {
        if (!StringUtils.hasText(shift)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Default shift is required.");
        }
        String normalized = shift.trim().toUpperCase();
        if (!Weaver.SHIFTS.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift must be DAY or NIGHT.");
        }
        return normalized;
    }

    private BigDecimal requiredWage(BigDecimal wage) {
        if (wage == null || wage.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift wage must be greater than zero.");
        }
        return wage;
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
