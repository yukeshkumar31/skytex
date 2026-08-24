package com.skytex.repository;

import com.skytex.entity.EmployeeAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeAttendanceRepository extends JpaRepository<EmployeeAttendance, Long> {

    List<EmployeeAttendance> findByWorkDateBetweenOrderByWorkDateDescEmployeeIdAsc(
            LocalDate from, LocalDate to);

    List<EmployeeAttendance> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(
            Long employeeId, LocalDate from, LocalDate to);

    Optional<EmployeeAttendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);
}
