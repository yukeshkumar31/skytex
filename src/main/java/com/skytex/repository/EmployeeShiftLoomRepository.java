package com.skytex.repository;

import com.skytex.entity.EmployeeShiftLoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EmployeeShiftLoomRepository extends JpaRepository<EmployeeShiftLoom, Long> {

    List<EmployeeShiftLoom> findByShiftIdOrderByLoomNumberAsc(Long shiftId);

    List<EmployeeShiftLoom> findByShiftIdInOrderByLoomNumberAsc(Collection<Long> shiftIds);

    void deleteByShiftId(Long shiftId);

    long countByLoomNumber(String loomNumber);
}
