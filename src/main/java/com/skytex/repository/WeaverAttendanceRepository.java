package com.skytex.repository;

import com.skytex.entity.WeaverAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeaverAttendanceRepository extends JpaRepository<WeaverAttendance, Long> {

    List<WeaverAttendance> findByWorkDateBetweenOrderByWorkDateDescShiftTypeAscWeaverIdAsc(
            LocalDate from, LocalDate to);

    List<WeaverAttendance> findByWeaverIdAndWorkDateBetweenOrderByWorkDateDesc(
            Long weaverId, LocalDate from, LocalDate to);

    Optional<WeaverAttendance> findByWeaverIdAndWorkDateAndShiftType(
            Long weaverId, LocalDate workDate, String shiftType);
}
