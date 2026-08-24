package com.skytex.repository;

import com.skytex.entity.BillPaavu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BillPaavuRepository extends JpaRepository<BillPaavu, Long> {

    List<BillPaavu> findByBillId(Long billId);

    Optional<BillPaavu> findFirstByPaavuId(Long paavuId);

    List<BillPaavu> findByPaavuIdIn(Collection<Long> paavuIds);
}
