package com.skytex.service;

import com.skytex.controller.EmployeeShiftResponse;
import com.skytex.controller.SaveEmployeeShiftRequest;
import com.skytex.entity.Employee;
import com.skytex.entity.EmployeeShift;
import com.skytex.entity.EmployeeShiftLoom;
import com.skytex.entity.Loom;
import com.skytex.repository.EmployeeRepository;
import com.skytex.repository.EmployeeShiftLoomRepository;
import com.skytex.repository.EmployeeShiftRepository;
import com.skytex.repository.LoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EmployeeShiftService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeShiftService.class);

    private final EmployeeShiftRepository shiftRepository;
    private final EmployeeShiftLoomRepository shiftLoomRepository;
    private final EmployeeRepository employeeRepository;
    private final LoomRepository loomRepository;
    private final RollEventService rollEventService;

    public EmployeeShiftService(
            EmployeeShiftRepository shiftRepository,
            EmployeeShiftLoomRepository shiftLoomRepository,
            EmployeeRepository employeeRepository,
            LoomRepository loomRepository,
            RollEventService rollEventService) {
        this.shiftRepository = shiftRepository;
        this.shiftLoomRepository = shiftLoomRepository;
        this.employeeRepository = employeeRepository;
        this.loomRepository = loomRepository;
        this.rollEventService = rollEventService;
    }

    public List<EmployeeShiftResponse> list(LocalDate from, LocalDate to, Long employeeId) {
        if (from == null || to == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date range (from, to) is required.");
        }
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "From date must be on or before to date.");
        }

        List<EmployeeShift> shifts = employeeId == null
                ? shiftRepository.findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(from, to)
                : shiftRepository.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employeeId, from, to);

        return toResponses(shifts);
    }

    @Transactional
    public EmployeeShiftResponse save(SaveEmployeeShiftRequest request) {
        if (request.getEmployeeId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee is required.");
        }
        if (request.getWorkDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Work date is required.");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found."));

        LocalTime start = request.getStartTime() != null ? request.getStartTime() : EmployeeShift.DEFAULT_START;
        LocalTime end = request.getEndTime() != null ? request.getEndTime() : EmployeeShift.DEFAULT_END;
        List<String> looms = normalizeLooms(request.getLoomNumbers());

        EmployeeShift shift = shiftRepository
                .findByEmployeeIdAndWorkDate(employee.getId(), request.getWorkDate())
                .orElseGet(EmployeeShift::new);

        boolean creating = shift.getId() == null;
        shift.setEmployeeId(employee.getId());
        shift.setWorkDate(request.getWorkDate());
        shift.setStartTime(start);
        shift.setEndTime(end);
        shift.setNotes(optionalText(request.getNotes()));
        if (creating) {
            shift.setCreatedAt(Instant.now());
        }
        EmployeeShift saved = shiftRepository.save(shift);

        shiftLoomRepository.deleteByShiftId(saved.getId());
        for (String loomNumber : looms) {
            EmployeeShiftLoom link = new EmployeeShiftLoom();
            link.setShiftId(saved.getId());
            link.setLoomNumber(loomNumber);
            shiftLoomRepository.save(link);
        }

        String loomLabel = looms.isEmpty() ? "no loom" : String.join(", ", looms);
        rollEventService.logPaavuEvent(
                RollEventService.SHIFT_LOGGED,
                employee.getEmployeeCode(),
                employee.getId(),
                employee.getName() + " — " + request.getWorkDate()
                        + " " + start + "–" + end + " on " + loomLabel);
        log.info("Shift logged: {} {} {}-{} looms={}",
                employee.getEmployeeCode(), request.getWorkDate(), start, end, loomLabel);

        return toResponses(List.of(saved)).getFirst();
    }

    @Transactional
    public void delete(Long id) {
        EmployeeShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shift not found."));
        shiftLoomRepository.deleteByShiftId(shift.getId());
        shiftRepository.delete(shift);
    }

    public static BigDecimal hoursBetween(LocalTime start, LocalTime end) {
        if (start == null || end == null) {
            return BigDecimal.ZERO;
        }
        LocalDate base = LocalDate.of(2000, 1, 1);
        LocalDateTime startDt = LocalDateTime.of(base, start);
        LocalDateTime endDt = LocalDateTime.of(base, end);
        if (!end.isAfter(start)) {
            // Overnight (21:00→09:00) or full day when start == end
            endDt = endDt.plusDays(1);
        }
        return BigDecimal.valueOf(Duration.between(startDt, endDt).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private List<EmployeeShiftResponse> toResponses(List<EmployeeShift> shifts) {
        if (shifts.isEmpty()) {
            return List.of();
        }
        Map<Long, Employee> employees = employeeRepository.findAllById(
                        shifts.stream().map(EmployeeShift::getEmployeeId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));
        Map<Long, List<String>> loomsByShift = shiftLoomRepository
                .findByShiftIdInOrderByLoomNumberAsc(shifts.stream().map(EmployeeShift::getId).toList())
                .stream()
                .collect(Collectors.groupingBy(
                        EmployeeShiftLoom::getShiftId,
                        Collectors.mapping(EmployeeShiftLoom::getLoomNumber, Collectors.toList())));

        List<EmployeeShiftResponse> responses = new ArrayList<>();
        for (EmployeeShift shift : shifts) {
            Employee employee = employees.get(shift.getEmployeeId());
            EmployeeShiftResponse response = new EmployeeShiftResponse();
            response.setId(shift.getId());
            response.setEmployeeId(shift.getEmployeeId());
            if (employee != null) {
                response.setEmployeeCode(employee.getEmployeeCode());
                response.setEmployeeName(employee.getName());
                response.setEmployeeRole(employee.getRole());
            }
            response.setWorkDate(shift.getWorkDate());
            response.setStartTime(shift.getStartTime());
            response.setEndTime(shift.getEndTime());
            response.setHoursWorked(hoursBetween(shift.getStartTime(), shift.getEndTime()));
            response.setLoomNumbers(loomsByShift.getOrDefault(shift.getId(), List.of()));
            response.setNotes(shift.getNotes());
            response.setCreatedAt(shift.getCreatedAt());
            responses.add(response);
        }
        return responses;
    }

    private List<String> normalizeLooms(List<String> loomNumbers) {
        if (loomNumbers == null || loomNumbers.isEmpty()) {
            return List.of();
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String raw : loomNumbers) {
            if (!StringUtils.hasText(raw)) {
                continue;
            }
            String loomNumber = raw.trim();
            Loom loom = loomRepository.findById(loomNumber)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Unknown loom: " + loomNumber));
            unique.add(loom.getLoomNumber());
        }
        return new ArrayList<>(unique);
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
