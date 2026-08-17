package com.skytex.repository;

import com.skytex.entity.Loom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoomRepository extends JpaRepository<Loom, String> {

    Optional<Loom> findByCurrentPaavuId(Long paavuId);
}
