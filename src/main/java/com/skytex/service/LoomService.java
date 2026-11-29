package com.skytex.service;

import com.skytex.controller.CreateLoomRequest;
import com.skytex.controller.LoomStatusResponse;
import com.skytex.entity.Loom;
import com.skytex.entity.LoomAssignment;
import com.skytex.entity.Paavu;
import com.skytex.repository.EmployeeShiftLoomRepository;
import com.skytex.repository.LoomAssignmentRepository;
import com.skytex.repository.LoomRepository;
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
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LoomService {

    private static final Logger log = LoggerFactory.getLogger(LoomService.class);
    private static final Pattern LOOM_NUMBER_PATTERN = Pattern.compile("^L-(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final LoomRepository loomRepository;
    private final PaavuRepository paavuRepository;
    private final LoomAssignmentRepository loomAssignmentRepository;
    private final RollRepository rollRepository;
    private final EmployeeShiftLoomRepository employeeShiftLoomRepository;
    private final RollEventService rollEventService;

    public LoomService(
            LoomRepository loomRepository,
            PaavuRepository paavuRepository,
            LoomAssignmentRepository loomAssignmentRepository,
            RollRepository rollRepository,
            EmployeeShiftLoomRepository employeeShiftLoomRepository,
            RollEventService rollEventService) {
        this.loomRepository = loomRepository;
        this.paavuRepository = paavuRepository;
        this.loomAssignmentRepository = loomAssignmentRepository;
        this.rollRepository = rollRepository;
        this.employeeShiftLoomRepository = employeeShiftLoomRepository;
        this.rollEventService = rollEventService;
    }

    public List<LoomStatusResponse> list() {
        return loomRepository.findAll().stream()
                .sorted(Comparator.comparing(Loom::getLoomNumber))
                .map(this::toStatus)
                .toList();
    }

    public LoomStatusResponse get(String loomNumber) {
        Loom loom = loomRepository.findById(loomNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loom not found."));
        return toStatus(loom);
    }

    @Transactional
    public LoomStatusResponse create(CreateLoomRequest request) {
        if (request == null || !StringUtils.hasText(request.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loom name is required.");
        }

        String loomNumber = StringUtils.hasText(request.getLoomNumber())
                ? normalizeLoomNumber(request.getLoomNumber())
                : nextLoomNumber();

        if (loomRepository.existsById(loomNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Loom " + loomNumber + " already exists.");
        }

        Loom loom = new Loom();
        loom.setLoomNumber(loomNumber);
        loom.setName(request.getName().trim());
        loom.setCurrentPaavuId(null);
        loomRepository.save(loom);

        rollEventService.logPaavuEvent(
                RollEventService.LOOM_CREATED,
                loomNumber,
                null,
                "Loom " + loomNumber + " (" + loom.getName() + ") added");
        log.info("Loom created: {} — {}", loomNumber, loom.getName());
        return toStatus(loom);
    }

    @Transactional
    public void delete(String loomNumber) {
        Loom loom = loomRepository.findById(loomNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loom not found."));
        if (loom.getCurrentPaavuId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unload the paavu before deleting this loom.");
        }
        if (employeeShiftLoomRepository.countByLoomNumber(loom.getLoomNumber()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a loom that is on shift logs.");
        }
        loomAssignmentRepository.deleteByLoomNumber(loom.getLoomNumber());
        loomRepository.delete(loom);
        rollEventService.logPaavuEvent(
                RollEventService.LOOM_DELETED,
                loom.getLoomNumber(),
                null,
                "Loom " + loom.getLoomNumber() + " (" + loom.getName() + ") deleted");
        log.info("Loom deleted: {}", loom.getLoomNumber());
    }

    @Transactional
    public LoomStatusResponse load(String loomNumber, Long paavuId) {
        if (paavuId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paavu is required.");
        }
        Loom loom = loomRepository.findById(loomNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loom not found."));
        Paavu paavu = paavuRepository.findById(paavuId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paavu not found."));

        if (paavuId.equals(loom.getCurrentPaavuId())) {
            return toStatus(loom);
        }
        if (Paavu.isOnLoom(paavu.getStatus()) && !paavuId.equals(loom.getCurrentPaavuId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Paavu is already mounted on another loom.");
        }
        if (Paavu.COMPLETED.equals(paavu.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completed paavu cannot be loaded.");
        }
        if (!Paavu.isLoadable(paavu.getStatus()) && !Paavu.isOnLoom(paavu.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Paavu status " + paavu.getStatus() + " cannot be loaded.");
        }

        if (loom.getCurrentPaavuId() != null) {
            unloadInternal(loom, Paavu.UNLOADED);
        }

        loom.setCurrentPaavuId(paavu.getId());
        loomRepository.save(loom);
        paavu.setStatus(Paavu.MOUNTED);
        paavuRepository.save(paavu);

        LoomAssignment assignment = new LoomAssignment();
        assignment.setLoomNumber(loom.getLoomNumber());
        assignment.setPaavuId(paavu.getId());
        assignment.setStartedAt(Instant.now());
        loomAssignmentRepository.save(assignment);

        rollEventService.logPaavuEvent(
                RollEventService.LOOM_LOADED,
                paavu.getPaavuCode(),
                paavu.getId(),
                "Paavu " + paavu.getPaavuCode() + " loaded on " + loom.getName()
                        + " — weft " + paavu.getWeftDesignNumber()
                        + ", dobby " + paavu.getDobbyDesignNumber());
        log.info("Loaded {} on {}", paavu.getPaavuCode(), loom.getLoomNumber());
        return toStatus(loom);
    }

    @Transactional
    public LoomStatusResponse unload(String loomNumber) {
        Loom loom = loomRepository.findById(loomNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loom not found."));
        if (loom.getCurrentPaavuId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loom is already idle.");
        }
        unloadInternal(loom, Paavu.UNLOADED);
        return toStatus(loom);
    }

    public LoomStatusResponse toStatus(Loom loom) {
        LoomStatusResponse response = new LoomStatusResponse();
        response.setLoomNumber(loom.getLoomNumber());
        response.setName(loom.getName());
        response.setCurrentPaavuId(loom.getCurrentPaavuId());
        response.setStatus(loom.getCurrentPaavuId() == null ? "IDLE" : "LOADED");

        if (loom.getCurrentPaavuId() != null) {
            paavuRepository.findById(loom.getCurrentPaavuId()).ifPresent(paavu -> {
                long rollCount = rollRepository.countByPaavuId(paavu.getId());
                response.setPaavuCode(paavu.getPaavuCode());
                response.setPaavuStatus(paavu.getStatus());
                response.setCustomerName(paavu.getCustomerName());
                response.setWeftDesignNumber(paavu.getWeftDesignNumber());
                response.setDobbyDesignNumber(paavu.getDobbyDesignNumber());
                response.setClothImageUrl(paavu.getClothImageUrl());
                response.setWeftImageUrl(paavu.getWeftImageUrl());
                response.setDobbyImageUrl(paavu.getDobbyImageUrl());
                response.setRequiredWovenMeters(paavu.getRequiredWovenMeters());
                response.setWovenMeters(rollRepository.sumMetersByPaavuId(paavu.getId()));
                response.setRollCount(rollCount);
                response.setFirstPiecePending(rollCount == 0);
            });
            loomAssignmentRepository.findFirstByLoomNumberAndEndedAtIsNull(loom.getLoomNumber())
                    .ifPresent(assignment -> response.setLoadedAt(assignment.getStartedAt()));
        } else {
            response.setWovenMeters(BigDecimal.ZERO);
            response.setRollCount(0);
            response.setFirstPiecePending(false);
        }
        return response;
    }

    private void unloadInternal(Loom loom, String paavuStatus) {
        Long paavuId = loom.getCurrentPaavuId();
        loomAssignmentRepository.findFirstByLoomNumberAndEndedAtIsNull(loom.getLoomNumber())
                .ifPresent(assignment -> {
                    assignment.setEndedAt(Instant.now());
                    loomAssignmentRepository.save(assignment);
                });
        loom.setCurrentPaavuId(null);
        loomRepository.save(loom);

        if (paavuId != null) {
            paavuRepository.findById(paavuId).ifPresent(paavu -> {
                BigDecimal woven = rollRepository.sumMetersByPaavuId(paavu.getId());
                boolean complete = woven.compareTo(paavu.getRequiredWovenMeters()) >= 0;
                paavu.setStatus(complete ? Paavu.COMPLETED : paavuStatus);
                paavuRepository.save(paavu);
                rollEventService.logPaavuEvent(
                        RollEventService.LOOM_UNLOADED,
                        paavu.getPaavuCode(),
                        paavu.getId(),
                        "Paavu " + paavu.getPaavuCode() + " unloaded from " + loom.getName()
                                + " — status " + paavu.getStatus());
                log.info("Unloaded {} from {}", paavu.getPaavuCode(), loom.getLoomNumber());
            });
        }
    }

    private String nextLoomNumber() {
        int max = loomRepository.findAll().stream()
                .map(Loom::getLoomNumber)
                .map(this::parseLoomSequence)
                .max(Comparator.naturalOrder())
                .orElse(0);
        return String.format("L-%02d", max + 1);
    }

    private int parseLoomSequence(String loomNumber) {
        if (!StringUtils.hasText(loomNumber)) {
            return 0;
        }
        Matcher matcher = LOOM_NUMBER_PATTERN.matcher(loomNumber.trim());
        if (!matcher.matches()) {
            return 0;
        }
        return Integer.parseInt(matcher.group(1));
    }

    private String normalizeLoomNumber(String value) {
        String trimmed = value.trim().toUpperCase(Locale.ROOT);
        if (trimmed.matches("^\\d+$")) {
            return String.format("L-%02d", Integer.parseInt(trimmed));
        }
        if (!LOOM_NUMBER_PATTERN.matcher(trimmed).matches() && !trimmed.matches("^[A-Z0-9][A-Z0-9_-]{0,19}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a loom number like L-05.");
        }
        return trimmed;
    }
}
