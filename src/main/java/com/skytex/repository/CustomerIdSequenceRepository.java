package com.skytex.repository;

import com.skytex.entity.CustomerIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CustomerIdSequenceRepository extends JpaRepository<CustomerIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from CustomerIdSequence s where s.id = 1")
    Optional<CustomerIdSequence> lockCurrent();
}
