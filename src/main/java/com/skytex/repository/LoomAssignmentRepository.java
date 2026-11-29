package com.skytex.repository;

import com.skytex.entity.LoomAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoomAssignmentRepository extends JpaRepository<LoomAssignment, Long> {

    Optional<LoomAssignment> findFirstByLoomNumberAndEndedAtIsNull(String loomNumber);

    Optional<LoomAssignment> findFirstByPaavuIdAndEndedAtIsNull(Long paavuId);

    List<LoomAssignment> findByLoomNumberOrderByStartedAtDesc(String loomNumber);

    List<LoomAssignment> findAllByOrderByStartedAtDesc();

    void deleteByPaavuId(Long paavuId);

    void deleteByLoomNumber(String loomNumber);
}
