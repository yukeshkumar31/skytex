package com.skytex.repository;

import com.skytex.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByBillNo(String billNo);

    List<Bill> findAllByOrderByCreatedAtDesc();

    List<Bill> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
