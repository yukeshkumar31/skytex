package com.skytex.repository;

import com.skytex.entity.BillLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillLineRepository extends JpaRepository<BillLine, Long> {

    List<BillLine> findByBillIdOrderByIdAsc(Long billId);

    boolean existsByPaavuId(Long paavuId);
}
