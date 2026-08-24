package com.skytex.repository;

import com.skytex.entity.BillIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BillIdSequenceRepository extends JpaRepository<BillIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from BillIdSequence s where s.id = 1")
    Optional<BillIdSequence> lockCurrent();
}
