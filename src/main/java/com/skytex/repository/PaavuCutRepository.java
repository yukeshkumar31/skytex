package com.skytex.repository;

import com.skytex.entity.PaavuCut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaavuCutRepository extends JpaRepository<PaavuCut, Long> {

    List<PaavuCut> findByPaavuIdOrderByCreatedAtDescIdDesc(Long paavuId);

    @Query("select coalesce(sum(c.meters), 0) from PaavuCut c where c.paavuId = :paavuId")
    BigDecimal sumMetersByPaavuId(@Param("paavuId") Long paavuId);

    @Query("select coalesce(sum(c.cutCost), 0) from PaavuCut c where c.paavuId = :paavuId")
    BigDecimal sumCutCostByPaavuId(@Param("paavuId") Long paavuId);
}
