package com.skytex.controller;

import com.skytex.entity.Weaver;
import com.skytex.service.WeaverService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/weavers")
public class WeaverController {

    private final WeaverService weaverService;

    public WeaverController(WeaverService weaverService) {
        this.weaverService = weaverService;
    }

    @GetMapping
    public ResponseEntity<List<Weaver>> list(
            @RequestParam(name = "active_only", required = false, defaultValue = "false") boolean activeOnly) {
        return ResponseEntity.ok(weaverService.list(activeOnly));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Weaver> get(@PathVariable Long id) {
        return ResponseEntity.ok(weaverService.get(id));
    }

    @PostMapping
    public ResponseEntity<Weaver> create(@RequestBody WeaverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(weaverService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Weaver> update(@PathVariable Long id, @RequestBody WeaverRequest request) {
        return ResponseEntity.ok(weaverService.update(id, request));
    }
}
