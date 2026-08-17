package com.skytex.repository;

import com.skytex.entity.RollIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RollIdSequenceRepository extends JpaRepository<RollIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from RollIdSequence s where s.id = 1")
    Optional<RollIdSequence> lockCurrent();
}
