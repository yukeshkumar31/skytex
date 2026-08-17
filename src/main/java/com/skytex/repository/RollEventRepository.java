package com.skytex.repository;

import com.skytex.entity.RollEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RollEventRepository extends JpaRepository<RollEvent, Long>, JpaSpecificationExecutor<RollEvent> {
}
