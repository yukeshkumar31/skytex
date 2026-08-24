package com.skytex.repository;

import com.skytex.entity.Roll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface RollRepository extends JpaRepository<Roll, String> {

    List<Roll> findByStatusOrderByRollIdAsc(String status);

    List<Roll> findByRollIdIn(Collection<String> rollIds);

    long countByPaavuId(Long paavuId);

    @Query("select coalesce(sum(r.meters), 0) from Roll r where r.paavuId = :paavuId")
    BigDecimal sumMetersByPaavuId(@Param("paavuId") Long paavuId);

    @Query("select coalesce(sum(r.meters), 0) from Roll r where r.paavuId = :paavuId and upper(r.status) = 'DELIVERED'")
    BigDecimal sumDeliveredMetersByPaavuId(@Param("paavuId") Long paavuId);
}
