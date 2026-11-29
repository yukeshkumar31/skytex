package com.skytex.repository;

import com.skytex.entity.YarnReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface YarnReceiptRepository extends JpaRepository<YarnReceipt, Long> {

    List<YarnReceipt> findByPaavuIdOrderByReceivedOnDescIdDesc(Long paavuId);

    void deleteByPaavuId(Long paavuId);
}
