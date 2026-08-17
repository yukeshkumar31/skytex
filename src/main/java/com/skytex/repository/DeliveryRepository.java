package com.skytex.repository;

import com.skytex.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    List<Delivery> findAllByOrderByCreatedAtDesc();

    Optional<Delivery> findByChallanNo(String challanNo);
}
