package com.skytex.service;

import com.skytex.controller.CreateSalaryRunRequest;
import com.skytex.controller.SalaryLineResponse;
import com.skytex.controller.SalaryRunResponse;
import com.skytex.entity.SalaryLine;
import com.skytex.entity.SalaryRun;
import com.skytex.entity.SalaryRunIdSequence;
import com.skytex.entity.Weaver;
import com.skytex.entity.WeaverAttendance;
import com.skytex.repository.SalaryLineRepository;
import com.skytex.repository.SalaryRunIdSequenceRepository;
import com.skytex.repository.SalaryRunRepository;
import com.skytex.repository.WeaverAttendanceRepository;
import com.skytex.repository.WeaverRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SalaryRunService {

    private static final Logger log = LoggerFactory.getLogger(SalaryRunService.class);
    private static final BigDecimal HALF_MULTIPLIER = new BigDecimal("0.5");

    private final SalaryRunRepository salaryRunRepository;
    private final SalaryLineRepository salaryLineRepository;
    private final SalaryRunIdSequenceRepository salaryRunIdSequenceRepository;
    private final WeaverRepository weaverRepository;
    private final WeaverAttendanceRepository attendanceRepository;
    private final RollEventService rollEventService;

    public SalaryRunService(
            SalaryRunRepository salaryRunRepository,
            SalaryLineRepository salaryLineRepository,
            SalaryRunIdSequenceRepository salaryRunIdSequenceRepository,
            WeaverRepository weaverRepository,
            WeaverAttendanceRepository attendanceRepository,
            RollEventService rollEventService) {
        this.salaryRunRepository = salaryRunRepository;
        this.salaryLineRepository = salaryLineRepository;
        this.salaryRunIdSequenceRepository = salaryRunIdSequenceRepository;
        this.weaverRepository = weaverRepository;
        this.attendanceRepository = attendanceRepository;
        this.rollEventService = rollEventService;
    }

    public List<SalaryRunResponse> list() {
        return salaryRunRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public SalaryRunResponse getByRunNo(String runNo) {
        return toResponse(requireRun(runNo));
    }

    @Transactional
    public SalaryRunResponse create(CreateSalaryRunRequest request) {
        if (request.getPeriodStart() == null || request.getPeriodEnd() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary period start and end are required.");
        }
        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Period start must be on or before end.");
        }

        long id = nextRunId();
        SalaryRun run = new SalaryRun();
        run.setId(id);
        run.setRunNo(formatRunNo(id));
        run.setPeriodStart(request.getPeriodStart());
        run.setPeriodEnd(request.getPeriodEnd());
        run.setStatus(SalaryRun.DRAFT);
        run.setNotes(StringUtils.hasText(request.getNotes()) ? request.getNotes().trim() : null);
        run.setCreatedAt(Instant.now());
        salaryRunRepository.save(run);

        buildLines(run);
        rollEventService.logPaavuEvent(
                RollEventService.SALARY_RUN_CREATED,
                run.getRunNo(),
                run.getId(),
                "Salary run " + run.getRunNo() + " for "
                        + run.getPeriodStart() + " to " + run.getPeriodEnd());
        log.info("Salary run created: {}", run.getRunNo());
        return toResponse(run);
    }

    @Transactional
    public SalaryRunResponse recalculate(String runNo) {
        SalaryRun run = requireRun(runNo);
        if (SalaryRun.FINALIZED.equals(run.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Finalized salary runs cannot be recalculated.");
        }
        salaryLineRepository.deleteBySalaryRunId(run.getId());
        buildLines(run);
        return toResponse(run);
    }

    @Transactional
    public SalaryRunResponse finalizeRun(String runNo) {
        SalaryRun run = requireRun(runNo);
        if (SalaryRun.FINALIZED.equals(run.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary run is already finalized.");
        }
        if (salaryLineRepository.findBySalaryRunIdOrderByWeaverNameAsc(run.getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary run has no lines.");
        }
        run.setStatus(SalaryRun.FINALIZED);
        run.setFinalizedAt(Instant.now());
        salaryRunRepository.save(run);
        rollEventService.logPaavuEvent(
                RollEventService.SALARY_FINALIZED,
                run.getRunNo(),
                run.getId(),
                "Salary run " + run.getRunNo() + " finalized");
        return toResponse(run);
    }

    private void buildLines(SalaryRun run) {
        List<WeaverAttendance> attendance = attendanceRepository
                .findByWorkDateBetweenOrderByWorkDateDescShiftTypeAscWeaverIdAsc(
                        run.getPeriodStart(), run.getPeriodEnd());
        Map<Long, List<WeaverAttendance>> byWeaver = attendance.stream()
                .collect(Collectors.groupingBy(WeaverAttendance::getWeaverId));

        List<Weaver> weavers = weaverRepository.findAllByOrderByNameAsc();
        for (Weaver weaver : weavers) {
            List<WeaverAttendance> rows = byWeaver.getOrDefault(weaver.getId(), List.of());
            int present = 0;
            int half = 0;
            int absent = 0;
            for (WeaverAttendance row : rows) {
                switch (row.getStatus()) {
                    case WeaverAttendance.PRESENT -> present++;
                    case WeaverAttendance.HALF_DAY -> half++;
                    case WeaverAttendance.ABSENT, WeaverAttendance.LEAVE -> absent++;
                    default -> {
                    }
                }
            }

            BigDecimal wage = weaver.getShiftWage();
            BigDecimal gross = wage.multiply(BigDecimal.valueOf(present))
                    .add(wage.multiply(HALF_MULTIPLIER).multiply(BigDecimal.valueOf(half)))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal deductions = BigDecimal.ZERO;
            BigDecimal net = gross.subtract(deductions).setScale(2, RoundingMode.HALF_UP);

            if (rows.isEmpty() && !weaver.isActive()) {
                continue;
            }

            SalaryLine line = new SalaryLine();
            line.setSalaryRunId(run.getId());
            line.setWeaverId(weaver.getId());
            line.setWeaverCode(weaver.getWeaverCode());
            line.setWeaverName(weaver.getName());
            line.setShiftsPresent(present);
            line.setShiftsHalf(half);
            line.setShiftsAbsent(absent);
            line.setShiftWage(wage);
            line.setGrossAmount(gross);
            line.setDeductions(deductions);
            line.setNetAmount(net);
            salaryLineRepository.save(line);
        }
    }

    private SalaryRunResponse toResponse(SalaryRun run) {
        List<SalaryLine> lines = salaryLineRepository.findBySalaryRunIdOrderByWeaverNameAsc(run.getId());
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalDeductions = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;
        List<SalaryLineResponse> lineResponses = new ArrayList<>();
        for (SalaryLine line : lines) {
            totalGross = totalGross.add(line.getGrossAmount());
            totalDeductions = totalDeductions.add(line.getDeductions());
            totalNet = totalNet.add(line.getNetAmount());
            lineResponses.add(toLineResponse(line));
        }

        SalaryRunResponse response = new SalaryRunResponse();
        response.setId(run.getId());
        response.setRunNo(run.getRunNo());
        response.setPeriodStart(run.getPeriodStart());
        response.setPeriodEnd(run.getPeriodEnd());
        response.setStatus(run.getStatus());
        response.setNotes(run.getNotes());
        response.setCreatedAt(run.getCreatedAt());
        response.setFinalizedAt(run.getFinalizedAt());
        response.setTotalGross(totalGross);
        response.setTotalDeductions(totalDeductions);
        response.setTotalNet(totalNet);
        response.setLines(lineResponses);
        return response;
    }

    private SalaryLineResponse toLineResponse(SalaryLine line) {
        SalaryLineResponse response = new SalaryLineResponse();
        response.setId(line.getId());
        response.setWeaverId(line.getWeaverId());
        response.setWeaverCode(line.getWeaverCode());
        response.setWeaverName(line.getWeaverName());
        response.setShiftsPresent(line.getShiftsPresent());
        response.setShiftsHalf(line.getShiftsHalf());
        response.setShiftsAbsent(line.getShiftsAbsent());
        response.setShiftWage(line.getShiftWage());
        response.setGrossAmount(line.getGrossAmount());
        response.setDeductions(line.getDeductions());
        response.setNetAmount(line.getNetAmount());
        return response;
    }

    private SalaryRun requireRun(String runNo) {
        return salaryRunRepository.findByRunNo(runNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salary run not found."));
    }

    public static String formatRunNo(long id) {
        return String.format("SAL-%03d", id);
    }

    private long nextRunId() {
        SalaryRunIdSequence sequence = salaryRunIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Salary run ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        salaryRunIdSequenceRepository.save(sequence);
        return value;
    }
}
