package com.skytex.service;

import com.skytex.controller.EmployeeAttendanceResponse;
import com.skytex.controller.MarkAttendanceRequest;
import com.skytex.entity.Employee;
import com.skytex.entity.EmployeeAttendance;
import com.skytex.repository.EmployeeAttendanceRepository;
import com.skytex.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmployeeAttendanceService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeAttendanceService.class);

    private final EmployeeAttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final RollEventService rollEventService;

    public EmployeeAttendanceService(
            EmployeeAttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository,
            RollEventService rollEventService) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.rollEventService = rollEventService;
    }

    public List<EmployeeAttendanceResponse> list(LocalDate from, LocalDate to, Long employeeId) {
        if (from == null || to == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date range (from, to) is required.");
        }
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "From date must be on or before to date.");
        }

        List<EmployeeAttendance> rows = employeeId == null
                ? attendanceRepository.findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(from, to)
                : attendanceRepository.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employeeId, from, to);

        Map<Long, Employee> employees = employeeRepository.findAllById(
                rows.stream().map(EmployeeAttendance::getEmployeeId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Employee::getId, e -> e));

        return rows.stream().map(row -> toResponse(row, employees.get(row.getEmployeeId()))).toList();
    }

    @Transactional
    public EmployeeAttendanceResponse mark(MarkAttendanceRequest request) {
        if (request.getEmployeeId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee is required.");
        }
        if (request.getWorkDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Work date is required.");
        }
        String status = requiredStatus(request.getStatus());

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found."));

        EmployeeAttendance attendance = attendanceRepository
                .findByEmployeeIdAndWorkDate(employee.getId(), request.getWorkDate())
                .orElseGet(EmployeeAttendance::new);

        String shift = optionalShift(request.getShiftType(), employee);

        attendance.setEmployeeId(employee.getId());
        attendance.setWorkDate(request.getWorkDate());
        attendance.setShiftType(shift);
        attendance.setStatus(status);
        attendance.setLoomNumber(optionalText(request.getLoomNumber()));
        attendance.setNotes(optionalText(request.getNotes()));
        attendance.setMarkedAt(Instant.now());
        EmployeeAttendance saved = attendanceRepository.save(attendance);

        rollEventService.logPaavuEvent(
                RollEventService.ATTENDANCE_MARKED,
                employee.getEmployeeCode(),
                employee.getId(),
                employee.getName() + " — " + request.getWorkDate() + " → " + status);
        log.info("Attendance marked: {} {} {}", employee.getEmployeeCode(), request.getWorkDate(), status);
        return toResponse(saved, employee);
    }

    private EmployeeAttendanceResponse toResponse(EmployeeAttendance row, Employee employee) {
        EmployeeAttendanceResponse response = new EmployeeAttendanceResponse();
        response.setId(row.getId());
        response.setEmployeeId(row.getEmployeeId());
        if (employee != null) {
            response.setEmployeeCode(employee.getEmployeeCode());
            response.setEmployeeName(employee.getName());
            response.setEmployeeRole(employee.getRole());
        }
        response.setWorkDate(row.getWorkDate());
        response.setShiftType(row.getShiftType());
        response.setStatus(row.getStatus());
        response.setLoomNumber(row.getLoomNumber());
        response.setNotes(row.getNotes());
        response.setMarkedAt(row.getMarkedAt());
        return response;
    }

    private String optionalShift(String shift, Employee employee) {
        if (StringUtils.hasText(shift)) {
            String normalized = shift.trim().toUpperCase();
            if (!Employee.SHIFTS.contains(normalized)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift must be DAY or NIGHT.");
            }
            return normalized;
        }
        return employee.getDefaultShift();
    }

    private String requiredStatus(String status) {
        if (!StringUtils.hasText(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attendance status is required.");
        }
        String normalized = status.trim().toUpperCase();
        if (!EmployeeAttendance.STATUSES.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be PRESENT, ABSENT, HALF_DAY, or LEAVE.");
        }
        return normalized;
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
