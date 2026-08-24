package com.skytex.repository;

import com.skytex.entity.BillPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BillPaymentRepository extends JpaRepository<BillPayment, Long> {

    List<BillPayment> findByBillIdOrderByPaidOnDescIdDesc(Long billId);

    @Query("select coalesce(sum(p.amount), 0) from BillPayment p where p.billId = :billId")
    BigDecimal sumAmountByBillId(@Param("billId") Long billId);
}
