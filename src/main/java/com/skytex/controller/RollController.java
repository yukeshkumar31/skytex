package com.skytex.controller;

import com.skytex.entity.Roll;
import com.skytex.service.RollService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rolls")
public class RollController {

    private static final Logger log = LoggerFactory.getLogger(RollController.class);

    private final RollService rollService;

    public RollController(RollService rollService) {
        this.rollService = rollService;
    }

    @GetMapping
    public ResponseEntity<List<Roll>> listRolls(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(rollService.list(status));
    }

    @GetMapping("/{rollId}")
    public ResponseEntity<Roll> getRoll(@PathVariable String rollId) {
        return rollService.findByRollId(rollId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Roll> createRoll(@RequestBody CreateRollRequest request) {
        try {
            Roll created = rollService.createRoll(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException ex) {
            log.warn("Create roll rejected: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PatchMapping("/{rollId}")
    public ResponseEntity<Roll> updateRollStatus(
            @PathVariable String rollId,
            @RequestBody RollStatusRequest request) {
        return rollService.updateStatus(rollId, request.getStatus())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
