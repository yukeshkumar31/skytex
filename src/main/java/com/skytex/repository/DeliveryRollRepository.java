package com.skytex.repository;

import com.skytex.entity.DeliveryRoll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryRollRepository extends JpaRepository<DeliveryRoll, Long> {

    List<DeliveryRoll> findByDeliveryIdOrderByIdAsc(Long deliveryId);
}
