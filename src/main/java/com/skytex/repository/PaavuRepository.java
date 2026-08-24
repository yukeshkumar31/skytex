package com.skytex.repository;

import com.skytex.entity.Paavu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaavuRepository extends JpaRepository<Paavu, Long> {

    List<Paavu> findAllByOrderByCreatedAtDesc();

    List<Paavu> findByStatusIn(List<String> statuses);

    long countByCustomerId(Long customerId);

    List<Paavu> findByCustomerId(Long customerId);
}
