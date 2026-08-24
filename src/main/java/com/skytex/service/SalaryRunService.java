package com.skytex.service;

import com.skytex.controller.CreateSalaryRunRequest;
import com.skytex.controller.SalaryLineResponse;
import com.skytex.controller.SalaryRunResponse;
import com.skytex.entity.Employee;
import com.skytex.entity.EmployeeAttendance;
import com.skytex.entity.SalaryLine;
import com.skytex.entity.SalaryRun;
import com.skytex.entity.SalaryRunIdSequence;
import com.skytex.repository.EmployeeAttendanceRepository;
import com.skytex.repository.EmployeeRepository;
import com.skytex.repository.SalaryLineRepository;
import com.skytex.repository.SalaryRunIdSequenceRepository;
import com.skytex.repository.SalaryRunRepository;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SalaryRunService {

    private static final Logger log = LoggerFactory.getLogger(SalaryRunService.class);
    private static final BigDecimal HALF_MULTIPLIER = new BigDecimal("0.5");
    public static final int WORKING_DAYS_PER_WEEK = 6;

    private final SalaryRunRepository salaryRunRepository;
    private final SalaryLineRepository salaryLineRepository;
    private final SalaryRunIdSequenceRepository salaryRunIdSequenceRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeAttendanceRepository attendanceRepository;
    private final RollEventService rollEventService;

    public SalaryRunService(
            SalaryRunRepository salaryRunRepository,
            SalaryLineRepository salaryLineRepository,
            SalaryRunIdSequenceRepository salaryRunIdSequenceRepository,
            EmployeeRepository employeeRepository,
            EmployeeAttendanceRepository attendanceRepository,
            RollEventService rollEventService) {
        this.salaryRunRepository = salaryRunRepository;
        this.salaryLineRepository = salaryLineRepository;
        this.salaryRunIdSequenceRepository = salaryRunIdSequenceRepository;
        this.employeeRepository = employeeRepository;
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Weekly period start and end are required.");
        }
        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Period start must be on or before end.");
        }
        validateWeeklyPeriod(request.getPeriodStart(), request.getPeriodEnd());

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
                "Weekly salary " + run.getRunNo() + " for "
                        + run.getPeriodStart() + " to " + run.getPeriodEnd());
        log.info("Weekly salary run created: {}", run.getRunNo());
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
        if (salaryLineRepository.findBySalaryRunIdOrderByEmployeeNameAsc(run.getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary run has no lines.");
        }
        run.setStatus(SalaryRun.FINALIZED);
        run.setFinalizedAt(Instant.now());
        salaryRunRepository.save(run);
        rollEventService.logPaavuEvent(
                RollEventService.SALARY_FINALIZED,
                run.getRunNo(),
                run.getId(),
                "Weekly salary " + run.getRunNo() + " finalized");
        return toResponse(run);
    }

    private void validateWeeklyPeriod(LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days > 7) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Weekly salary period must be 7 days or less (got " + days + " days).");
        }
    }

    private void buildLines(SalaryRun run) {
        List<EmployeeAttendance> attendance = attendanceRepository
                .findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(
                        run.getPeriodStart(), run.getPeriodEnd());
        Map<Long, List<EmployeeAttendance>> byEmployee = attendance.stream()
                .collect(Collectors.groupingBy(EmployeeAttendance::getEmployeeId));

        BigDecimal dailyDivisor = BigDecimal.valueOf(WORKING_DAYS_PER_WEEK);

        for (Employee employee : employeeRepository.findAllByOrderByNameAsc()) {
            List<EmployeeAttendance> rows = byEmployee.getOrDefault(employee.getId(), List.of());
            int present = 0;
            int half = 0;
            int absent = 0;
            for (EmployeeAttendance row : rows) {
                switch (row.getStatus()) {
                    case EmployeeAttendance.PRESENT -> present++;
                    case EmployeeAttendance.HALF_DAY -> half++;
                    case EmployeeAttendance.ABSENT, EmployeeAttendance.LEAVE -> absent++;
                    default -> {
                    }
                }
            }

            if (rows.isEmpty() && !employee.isActive()) {
                continue;
            }

            BigDecimal dailyWage = employee.getWeeklyWage()
                    .divide(dailyDivisor, 4, RoundingMode.HALF_UP);
            BigDecimal paidDays = BigDecimal.valueOf(present)
                    .add(HALF_MULTIPLIER.multiply(BigDecimal.valueOf(half)));
            BigDecimal gross = dailyWage.multiply(paidDays).setScale(2, RoundingMode.HALF_UP);
            BigDecimal deductions = BigDecimal.ZERO;
            BigDecimal net = gross.subtract(deductions).setScale(2, RoundingMode.HALF_UP);

            if (rows.isEmpty() && gross.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            SalaryLine line = new SalaryLine();
            line.setSalaryRunId(run.getId());
            line.setEmployeeId(employee.getId());
            line.setEmployeeCode(employee.getEmployeeCode());
            line.setEmployeeName(employee.getName());
            line.setEmployeeRole(employee.getRole());
            line.setDaysPresent(present);
            line.setDaysHalf(half);
            line.setDaysAbsent(absent);
            line.setWeeklyWage(employee.getWeeklyWage());
            line.setGrossAmount(gross);
            line.setDeductions(deductions);
            line.setNetAmount(net);
            salaryLineRepository.save(line);
        }
    }

    private SalaryRunResponse toResponse(SalaryRun run) {
        List<SalaryLine> lines = salaryLineRepository.findBySalaryRunIdOrderByEmployeeNameAsc(run.getId());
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
        response.setEmployeeId(line.getEmployeeId());
        response.setEmployeeCode(line.getEmployeeCode());
        response.setEmployeeName(line.getEmployeeName());
        response.setEmployeeRole(line.getEmployeeRole());
        response.setDaysPresent(line.getDaysPresent());
        response.setDaysHalf(line.getDaysHalf());
        response.setDaysAbsent(line.getDaysAbsent());
        response.setWeeklyWage(line.getWeeklyWage());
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
