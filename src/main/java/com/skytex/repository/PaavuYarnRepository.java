package com.skytex.repository;

import com.skytex.entity.PaavuYarn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaavuYarnRepository extends JpaRepository<PaavuYarn, Long> {

    List<PaavuYarn> findByPaavuIdOrderByIdAsc(Long paavuId);

    void deleteByPaavuId(Long paavuId);
}
