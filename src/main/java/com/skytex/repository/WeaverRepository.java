package com.skytex.repository;

import com.skytex.entity.Weaver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeaverRepository extends JpaRepository<Weaver, Long> {

    List<Weaver> findAllByOrderByNameAsc();

    List<Weaver> findByActiveTrueOrderByNameAsc();
}
