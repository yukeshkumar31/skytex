package com.skytex.service;

import com.skytex.controller.CreateSalaryRunRequest;
import com.skytex.controller.SalaryLineResponse;
import com.skytex.controller.SalaryRunResponse;
import com.skytex.entity.Employee;
import com.skytex.entity.EmployeeShift;
import com.skytex.entity.SalaryLine;
import com.skytex.entity.SalaryRun;
import com.skytex.entity.SalaryRunIdSequence;
import com.skytex.repository.EmployeeRepository;
import com.skytex.repository.EmployeeShiftRepository;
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
import java.time.DayOfWeek;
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
    public static final int WORKING_DAYS_PER_WEEK = 6;

    private final SalaryRunRepository salaryRunRepository;
    private final SalaryLineRepository salaryLineRepository;
    private final SalaryRunIdSequenceRepository salaryRunIdSequenceRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeShiftRepository shiftRepository;
    private final RollEventService rollEventService;

    public SalaryRunService(
            SalaryRunRepository salaryRunRepository,
            SalaryLineRepository salaryLineRepository,
            SalaryRunIdSequenceRepository salaryRunIdSequenceRepository,
            EmployeeRepository employeeRepository,
            EmployeeShiftRepository shiftRepository,
            RollEventService rollEventService) {
        this.salaryRunRepository = salaryRunRepository;
        this.salaryLineRepository = salaryLineRepository;
        this.salaryRunIdSequenceRepository = salaryRunIdSequenceRepository;
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Period start and end are required.");
        }
        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Period start must be on or before end.");
        }
        String periodType = requiredPayPeriodType(request.getPayPeriodType());
        if (SalaryRun.WEEKLY.equals(periodType)) {
            validateWeeklyPeriod(request.getPeriodStart(), request.getPeriodEnd());
        } else {
            validateMonthlyPeriod(request.getPeriodStart(), request.getPeriodEnd());
        }

        long id = nextRunId();
        SalaryRun run = new SalaryRun();
        run.setId(id);
        run.setRunNo(formatRunNo(id));
        run.setPayPeriodType(periodType);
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
                periodType.toLowerCase() + " salary " + run.getRunNo() + " for "
                        + run.getPeriodStart() + " to " + run.getPeriodEnd());
        log.info("{} salary run created: {}", periodType, run.getRunNo());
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
                run.getPayPeriodType().toLowerCase() + " salary " + run.getRunNo() + " finalized");
        return toResponse(run);
    }

    private String requiredPayPeriodType(String payPeriodType) {
        if (!StringUtils.hasText(payPeriodType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pay period type is required (WEEKLY or MONTHLY).");
        }
        String normalized = payPeriodType.trim().toUpperCase();
        if (!SalaryRun.WEEKLY.equals(normalized) && !SalaryRun.MONTHLY.equals(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pay period type must be WEEKLY or MONTHLY.");
        }
        return normalized;
    }

    private void validateWeeklyPeriod(LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days > 7) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Weekly salary period must be 7 days or less (got " + days + " days).");
        }
    }

    private void validateMonthlyPeriod(LocalDate start, LocalDate end) {
        if (start.getMonth() != end.getMonth() || start.getYear() != end.getYear()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Monthly salary period must fall within a single calendar month.");
        }
    }

    private void buildLines(SalaryRun run) {
        List<EmployeeShift> shifts = shiftRepository
                .findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(
                        run.getPeriodStart(), run.getPeriodEnd());
        Map<Long, List<EmployeeShift>> byEmployee = shifts.stream()
                .collect(Collectors.groupingBy(EmployeeShift::getEmployeeId));

        for (Employee employee : employeeRepository.findAllByOrderByNameAsc()) {
            if (!includedInRun(employee, run.getPayPeriodType())) {
                continue;
            }

            List<EmployeeShift> rows = byEmployee.getOrDefault(employee.getId(), List.of());
            if (rows.isEmpty() && !employee.isActive()) {
                continue;
            }

            int shiftsWorked = rows.size();
            BigDecimal hoursWorked = rows.stream()
                    .map(shift -> EmployeeShiftService.hoursBetween(shift.getStartTime(), shift.getEndTime()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal paidDays = BigDecimal.valueOf(shiftsWorked);
            BigDecimal gross = calculateGross(
                    employee, paidDays, run.getPeriodStart(), run.getPeriodEnd());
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
            line.setShiftsWorked(shiftsWorked);
            line.setHoursWorked(hoursWorked);
            line.setPayFrequency(employee.getPayFrequency());
            line.setWageRate(employee.getWageRate());
            line.setGrossAmount(gross);
            line.setDeductions(deductions);
            line.setNetAmount(net);
            salaryLineRepository.save(line);
        }
    }

    static boolean includedInRun(Employee employee, String payPeriodType) {
        return switch (payPeriodType) {
            case SalaryRun.WEEKLY -> Employee.DAILY.equals(employee.getPayFrequency())
                    || Employee.WEEKLY.equals(employee.getPayFrequency());
            case SalaryRun.MONTHLY -> Employee.MONTHLY.equals(employee.getPayFrequency());
            default -> false;
        };
    }

    static BigDecimal calculateGross(
            Employee employee,
            BigDecimal paidDays,
            LocalDate periodStart,
            LocalDate periodEnd) {
        BigDecimal gross = switch (employee.getPayFrequency()) {
            case Employee.DAILY -> employee.getWageRate().multiply(paidDays);
            case Employee.WEEKLY -> employee.getWageRate()
                    .multiply(paidDays)
                    .divide(BigDecimal.valueOf(WORKING_DAYS_PER_WEEK), 4, RoundingMode.HALF_UP);
            case Employee.MONTHLY -> {
                int workingDays = workingDaysInPeriod(periodStart, periodEnd);
                if (workingDays == 0) {
                    yield BigDecimal.ZERO;
                }
                yield employee.getWageRate()
                        .multiply(paidDays)
                        .divide(BigDecimal.valueOf(workingDays), 4, RoundingMode.HALF_UP);
            }
            default -> BigDecimal.ZERO;
        };
        return gross.setScale(2, RoundingMode.HALF_UP);
    }

    static int workingDaysInPeriod(LocalDate start, LocalDate end) {
        int count = 0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return count;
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
        response.setPayPeriodType(run.getPayPeriodType());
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
        response.setShiftsWorked(line.getShiftsWorked());
        response.setHoursWorked(line.getHoursWorked());
        response.setPayFrequency(line.getPayFrequency());
        response.setWageRate(line.getWageRate());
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
