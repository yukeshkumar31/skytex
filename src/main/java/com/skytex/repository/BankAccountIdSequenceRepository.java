package com.skytex.repository;

import com.skytex.entity.BankAccountIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BankAccountIdSequenceRepository extends JpaRepository<BankAccountIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from BankAccountIdSequence s where s.id = 1")
    Optional<BankAccountIdSequence> lockCurrent();
}
