package com.skytex.controller;

import com.skytex.service.SalaryRunService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/salary-runs")
public class SalaryRunController {

    private final SalaryRunService salaryRunService;

    public SalaryRunController(SalaryRunService salaryRunService) {
        this.salaryRunService = salaryRunService;
    }

    @GetMapping
    public ResponseEntity<List<SalaryRunResponse>> list() {
        return ResponseEntity.ok(salaryRunService.list());
    }

    @GetMapping("/{runNo}")
    public ResponseEntity<SalaryRunResponse> get(@PathVariable String runNo) {
        return ResponseEntity.ok(salaryRunService.getByRunNo(runNo));
    }

    @PostMapping
    public ResponseEntity<SalaryRunResponse> create(@RequestBody CreateSalaryRunRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(salaryRunService.create(request));
    }

    @PostMapping("/{runNo}/recalculate")
    public ResponseEntity<SalaryRunResponse> recalculate(@PathVariable String runNo) {
        return ResponseEntity.ok(salaryRunService.recalculate(runNo));
    }

    @PostMapping("/{runNo}/finalize")
    public ResponseEntity<SalaryRunResponse> finalizeRun(@PathVariable String runNo) {
        return ResponseEntity.ok(salaryRunService.finalizeRun(runNo));
    }
}
