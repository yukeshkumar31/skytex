package com.skytex.repository;

import com.skytex.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    List<Delivery> findAllByOrderByCreatedAtDesc();

    Optional<Delivery> findByChallanNo(String challanNo);

    List<Delivery> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant from, Instant to);
}
