package com.skytex.repository;

import com.skytex.entity.DeliveryIdSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DeliveryIdSequenceRepository extends JpaRepository<DeliveryIdSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DeliveryIdSequence s where s.id = 1")
    Optional<DeliveryIdSequence> lockCurrent();
}
