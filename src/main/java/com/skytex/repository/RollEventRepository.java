package com.skytex.repository;

import com.skytex.entity.RollEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;

public interface RollEventRepository extends JpaRepository<RollEvent, Long>, JpaSpecificationExecutor<RollEvent> {

    List<RollEvent> findByEventTypeAndCreatedAtBetweenOrderByCreatedAtAsc(
            String eventType, Instant from, Instant to);
}
