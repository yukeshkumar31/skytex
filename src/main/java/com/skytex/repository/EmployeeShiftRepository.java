package com.skytex.repository;

import com.skytex.entity.EmployeeShift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeShiftRepository extends JpaRepository<EmployeeShift, Long> {

    List<EmployeeShift> findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(LocalDate from, LocalDate to);

    List<EmployeeShift> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(
            Long employeeId, LocalDate from, LocalDate to);

    Optional<EmployeeShift> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);

    long countByEmployeeId(Long employeeId);
}
