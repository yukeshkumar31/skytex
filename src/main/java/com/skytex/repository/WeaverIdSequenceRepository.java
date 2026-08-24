package com.skytex.repository;

import com.skytex.entity.WeaverIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface WeaverIdSequenceRepository extends JpaRepository<WeaverIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from WeaverIdSequence s where s.id = 1")
    Optional<WeaverIdSequence> lockCurrent();
}
