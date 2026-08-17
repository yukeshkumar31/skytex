package com.skytex.repository;

import com.skytex.entity.PaavuIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PaavuIdSequenceRepository extends JpaRepository<PaavuIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from PaavuIdSequence s where s.id = 1")
    Optional<PaavuIdSequence> lockCurrent();
}
