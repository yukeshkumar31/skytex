package com.skytex.controller;

import com.skytex.service.LoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/looms")
public class LoomController {

    private final LoomService loomService;

    public LoomController(LoomService loomService) {
        this.loomService = loomService;
    }

    @GetMapping
    public ResponseEntity<List<LoomStatusResponse>> list() {
        return ResponseEntity.ok(loomService.list());
    }

    @PostMapping
    public ResponseEntity<LoomStatusResponse> create(@RequestBody CreateLoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loomService.create(request));
    }

    @GetMapping("/{loomNumber}")
    public ResponseEntity<LoomStatusResponse> get(@PathVariable String loomNumber) {
        return ResponseEntity.ok(loomService.get(loomNumber));
    }

    @PostMapping("/{loomNumber}/load")
    public ResponseEntity<LoomStatusResponse> load(
            @PathVariable String loomNumber,
            @RequestBody LoadPaavuRequest request) {
        return ResponseEntity.ok(loomService.load(loomNumber, request.getPaavuId()));
    }

    @PostMapping("/{loomNumber}/unload")
    public ResponseEntity<LoomStatusResponse> unload(@PathVariable String loomNumber) {
        return ResponseEntity.ok(loomService.unload(loomNumber));
    }

    @DeleteMapping("/{loomNumber}")
    public ResponseEntity<Void> delete(@PathVariable String loomNumber) {
        loomService.delete(loomNumber);
        return ResponseEntity.noContent().build();
    }
}
