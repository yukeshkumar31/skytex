package com.skytex.repository;

import com.skytex.entity.SalaryLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaryLineRepository extends JpaRepository<SalaryLine, Long> {

    List<SalaryLine> findBySalaryRunIdOrderByEmployeeNameAsc(Long salaryRunId);

    void deleteBySalaryRunId(Long salaryRunId);

    long countByEmployeeId(Long employeeId);
}
