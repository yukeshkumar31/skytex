package com.skytex.controller;

import com.skytex.service.WeaverAttendanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/weaver-attendance")
public class WeaverAttendanceController {

    private final WeaverAttendanceService attendanceService;

    public WeaverAttendanceController(WeaverAttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public ResponseEntity<List<WeaverAttendanceResponse>> list(
            @RequestParam(name = "from") LocalDate from,
            @RequestParam(name = "to") LocalDate to,
            @RequestParam(name = "weaver_id", required = false) Long weaverId) {
        return ResponseEntity.ok(attendanceService.list(from, to, weaverId));
    }

    @PostMapping
    public ResponseEntity<WeaverAttendanceResponse> mark(@RequestBody MarkAttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.mark(request));
    }
}
