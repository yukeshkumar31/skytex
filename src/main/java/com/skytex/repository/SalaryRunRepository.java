package com.skytex.repository;

import com.skytex.entity.SalaryRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaryRunRepository extends JpaRepository<SalaryRun, Long> {

    Optional<SalaryRun> findByRunNo(String runNo);

    List<SalaryRun> findAllByOrderByCreatedAtDesc();
}
