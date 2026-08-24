package com.skytex.repository;

import com.skytex.entity.EmployeeIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EmployeeIdSequenceRepository extends JpaRepository<EmployeeIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from EmployeeIdSequence s where s.id = 1")
    Optional<EmployeeIdSequence> lockCurrent();
}
