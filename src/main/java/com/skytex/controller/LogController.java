package com.skytex.controller;

import com.skytex.service.RollEventService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final RollEventService rollEventService;

    public LogController(RollEventService rollEventService) {
        this.rollEventService = rollEventService;
    }

    @GetMapping
    public ResponseEntity<LogsPageResponse> getLogs(
            @RequestParam(name = "event_type", required = false) String eventType,
            @RequestParam(name = "roll_id", required = false) String rollId,
            @RequestParam(name = "job_id", required = false) Long jobId,
            @RequestParam(required = false) String status,
            @RequestParam(name = "date_from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(name = "date_to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        LogsPageResponse response = rollEventService.search(
                eventType, rollId, jobId, status, dateFrom, dateTo, search, page, size);
        return ResponseEntity.ok(response);
    }
}
