package com.skytex.service;

import com.skytex.controller.EmployeeRequest;
import com.skytex.entity.Employee;
import com.skytex.entity.EmployeeIdSequence;
import com.skytex.repository.EmployeeIdSequenceRepository;
import com.skytex.repository.EmployeeRepository;
import com.skytex.repository.EmployeeShiftRepository;
import com.skytex.repository.SalaryLineRepository;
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
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final EmployeeIdSequenceRepository employeeIdSequenceRepository;
    private final EmployeeShiftRepository employeeShiftRepository;
    private final SalaryLineRepository salaryLineRepository;
    private final RollEventService rollEventService;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            EmployeeIdSequenceRepository employeeIdSequenceRepository,
            EmployeeShiftRepository employeeShiftRepository,
            SalaryLineRepository salaryLineRepository,
            RollEventService rollEventService) {
        this.employeeRepository = employeeRepository;
        this.employeeIdSequenceRepository = employeeIdSequenceRepository;
        this.employeeShiftRepository = employeeShiftRepository;
        this.salaryLineRepository = salaryLineRepository;
        this.rollEventService = rollEventService;
    }

    public List<Employee> list(boolean activeOnly, String role) {
        if (StringUtils.hasText(role)) {
            String normalized = role.trim().toUpperCase();
            List<Employee> byRole = employeeRepository.findByRoleOrderByNameAsc(normalized);
            return activeOnly ? byRole.stream().filter(Employee::isActive).toList() : byRole;
        }
        return activeOnly
                ? employeeRepository.findByActiveTrueOrderByNameAsc()
                : employeeRepository.findAllByOrderByNameAsc();
    }

    public Employee get(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found."));
    }

    @Transactional
    public Employee create(EmployeeRequest request) {
        Employee employee = new Employee();
        long id = nextEmployeeId();
        employee.setId(id);
        employee.setEmployeeCode(formatEmployeeCode(id));
        applyRequest(employee, request);
        if (request.getActive() == null) {
            employee.setActive(true);
        }
        employee.setCreatedAt(Instant.now());
        Employee saved = employeeRepository.save(employee);

        rollEventService.logPaavuEvent(
                RollEventService.EMPLOYEE_CREATED,
                saved.getEmployeeCode(),
                saved.getId(),
                saved.getRole() + " " + saved.getName() + " added — "
                        + saved.getPayFrequency().toLowerCase() + " wage " + saved.getWageRate());
        log.info("Employee created: {} ({})", saved.getEmployeeCode(), saved.getName());
        return saved;
    }

    @Transactional
    public Employee update(Long id, EmployeeRequest request) {
        Employee employee = get(id);
        applyRequest(employee, request);
        Employee saved = employeeRepository.save(employee);
        rollEventService.logPaavuEvent(
                RollEventService.EMPLOYEE_UPDATED,
                saved.getEmployeeCode(),
                saved.getId(),
                "Employee " + saved.getName() + " updated");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = get(id);
        if (employeeShiftRepository.countByEmployeeId(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete staff with shift logs. Mark them inactive instead.");
        }
        if (salaryLineRepository.countByEmployeeId(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete staff who appear on a salary run. Mark them inactive instead.");
        }
        employeeRepository.delete(employee);
        rollEventService.logPaavuEvent(
                RollEventService.EMPLOYEE_DELETED,
                employee.getEmployeeCode(),
                employee.getId(),
                "Employee " + employee.getName() + " deleted");
        log.info("Employee deleted: {} ({})", employee.getEmployeeCode(), employee.getName());
    }

    public static String formatEmployeeCode(long id) {
        return String.format("EMP-%03d", id);
    }

    private void applyRequest(Employee employee, EmployeeRequest request) {
        employee.setName(requiredName(request));
        employee.setPhone(optionalText(request.getPhone()));
        employee.setRole(requiredRole(request.getRole()));
        employee.setEmploymentType(requiredEmploymentType(request.getEmploymentType(), employee.getRole()));
        employee.setDefaultShift(optionalShift(request.getDefaultShift()));
        employee.setPayFrequency(requiredPayFrequency(request.getPayFrequency()));
        employee.setWageRate(requiredWage(request.getWageRate(), employee.getPayFrequency()));
        if (request.getActive() != null) {
            employee.setActive(request.getActive());
        }
        employee.setNotes(optionalText(request.getNotes()));
    }

    private long nextEmployeeId() {
        EmployeeIdSequence sequence = employeeIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Employee ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        employeeIdSequenceRepository.save(sequence);
        return value;
    }

    private String requiredName(EmployeeRequest request) {
        if (request == null || !StringUtils.hasText(request.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee name is required.");
        }
        return request.getName().trim();
    }

    private String requiredRole(String role) {
        if (!StringUtils.hasText(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role is required.");
        }
        String normalized = role.trim().toUpperCase();
        if (!Employee.ROLES.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be WEAVER, ALTERNATE_WEAVER, SUPERVISOR, MANAGER, or ELECTRICIAN.");
        }
        return normalized;
    }

    private String requiredEmploymentType(String employmentType, String role) {
        if (StringUtils.hasText(employmentType)) {
            String normalized = employmentType.trim().toUpperCase();
            if (!Employee.EMPLOYMENT_TYPES.contains(normalized)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employment type must be PERMANENT or TEMPORARY.");
            }
            return normalized;
        }
        if (Employee.ALTERNATE_WEAVER.equals(role)) {
            return Employee.TEMPORARY;
        }
        return Employee.PERMANENT;
    }

    private String optionalShift(String shift) {
        if (!StringUtils.hasText(shift)) {
            return null;
        }
        String normalized = shift.trim().toUpperCase();
        if (!Employee.SHIFTS.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift must be DAY or NIGHT.");
        }
        return normalized;
    }

    private String requiredPayFrequency(String payFrequency) {
        if (!StringUtils.hasText(payFrequency)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pay frequency is required.");
        }
        String normalized = payFrequency.trim().toUpperCase();
        if (!Employee.PAY_FREQUENCIES.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pay frequency must be DAILY, WEEKLY, or MONTHLY.");
        }
        return normalized;
    }

    private BigDecimal requiredWage(BigDecimal wage, String payFrequency) {
        if (wage == null || wage.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    payFrequency.toLowerCase() + " wage rate must be greater than zero.");
        }
        return wage;
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
