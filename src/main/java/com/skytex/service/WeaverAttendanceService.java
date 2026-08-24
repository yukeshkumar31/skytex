package com.skytex.service;

import com.skytex.controller.MarkAttendanceRequest;
import com.skytex.controller.WeaverAttendanceResponse;
import com.skytex.entity.Weaver;
import com.skytex.entity.WeaverAttendance;
import com.skytex.repository.WeaverAttendanceRepository;
import com.skytex.repository.WeaverRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WeaverAttendanceService {

    private static final Logger log = LoggerFactory.getLogger(WeaverAttendanceService.class);

    private final WeaverAttendanceRepository attendanceRepository;
    private final WeaverRepository weaverRepository;
    private final RollEventService rollEventService;

    public WeaverAttendanceService(
            WeaverAttendanceRepository attendanceRepository,
            WeaverRepository weaverRepository,
            RollEventService rollEventService) {
        this.attendanceRepository = attendanceRepository;
        this.weaverRepository = weaverRepository;
        this.rollEventService = rollEventService;
    }

    public List<WeaverAttendanceResponse> list(LocalDate from, LocalDate to, Long weaverId) {
        if (from == null || to == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date range (from, to) is required.");
        }
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "From date must be on or before to date.");
        }

        List<WeaverAttendance> rows = weaverId == null
                ? attendanceRepository.findByWorkDateBetweenOrderByWorkDateDescShiftTypeAscWeaverIdAsc(from, to)
                : attendanceRepository.findByWeaverIdAndWorkDateBetweenOrderByWorkDateDesc(weaverId, from, to);

        Map<Long, Weaver> weavers = weaverRepository.findAllById(
                rows.stream().map(WeaverAttendance::getWeaverId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Weaver::getId, w -> w));

        return rows.stream().map(row -> toResponse(row, weavers.get(row.getWeaverId()))).toList();
    }

    @Transactional
    public WeaverAttendanceResponse mark(MarkAttendanceRequest request) {
        if (request.getWeaverId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Weaver is required.");
        }
        if (request.getWorkDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Work date is required.");
        }
        String shift = requiredShift(request.getShiftType());
        String status = requiredStatus(request.getStatus());

        Weaver weaver = weaverRepository.findById(request.getWeaverId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Weaver not found."));

        WeaverAttendance attendance = attendanceRepository
                .findByWeaverIdAndWorkDateAndShiftType(weaver.getId(), request.getWorkDate(), shift)
                .orElseGet(WeaverAttendance::new);

        attendance.setWeaverId(weaver.getId());
        attendance.setWorkDate(request.getWorkDate());
        attendance.setShiftType(shift);
        attendance.setStatus(status);
        attendance.setLoomNumber(optionalText(request.getLoomNumber()));
        attendance.setNotes(optionalText(request.getNotes()));
        attendance.setMarkedAt(Instant.now());
        WeaverAttendance saved = attendanceRepository.save(attendance);

        rollEventService.logPaavuEvent(
                RollEventService.ATTENDANCE_MARKED,
                weaver.getWeaverCode(),
                weaver.getId(),
                weaver.getName() + " — " + request.getWorkDate() + " " + shift + " → " + status);
        log.info("Attendance marked: {} {} {} {}", weaver.getWeaverCode(), request.getWorkDate(), shift, status);
        return toResponse(saved, weaver);
    }

    private WeaverAttendanceResponse toResponse(WeaverAttendance row, Weaver weaver) {
        WeaverAttendanceResponse response = new WeaverAttendanceResponse();
        response.setId(row.getId());
        response.setWeaverId(row.getWeaverId());
        if (weaver != null) {
            response.setWeaverCode(weaver.getWeaverCode());
            response.setWeaverName(weaver.getName());
        }
        response.setWorkDate(row.getWorkDate());
        response.setShiftType(row.getShiftType());
        response.setStatus(row.getStatus());
        response.setLoomNumber(row.getLoomNumber());
        response.setNotes(row.getNotes());
        response.setMarkedAt(row.getMarkedAt());
        return response;
    }

    private String requiredShift(String shift) {
        if (!StringUtils.hasText(shift)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift type is required.");
        }
        String normalized = shift.trim().toUpperCase();
        if (!Weaver.SHIFTS.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shift must be DAY or NIGHT.");
        }
        return normalized;
    }

    private String requiredStatus(String status) {
        if (!StringUtils.hasText(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attendance status is required.");
        }
        String normalized = status.trim().toUpperCase();
        if (!WeaverAttendance.STATUSES.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be PRESENT, ABSENT, HALF_DAY, or LEAVE.");
        }
        return normalized;
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
