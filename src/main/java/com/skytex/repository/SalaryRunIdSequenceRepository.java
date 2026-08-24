package com.skytex.repository;

import com.skytex.entity.SalaryRunIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SalaryRunIdSequenceRepository extends JpaRepository<SalaryRunIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SalaryRunIdSequence s where s.id = 1")
    Optional<SalaryRunIdSequence> lockCurrent();
}
