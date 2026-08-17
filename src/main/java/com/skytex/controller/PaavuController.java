package com.skytex.controller;

import com.skytex.entity.YarnReceipt;
import com.skytex.service.PaavuService;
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
@RequestMapping("/api/paavus")
public class PaavuController {

    private final PaavuService paavuService;

    public PaavuController(PaavuService paavuService) {
        this.paavuService = paavuService;
    }

    @GetMapping
    public ResponseEntity<List<PaavuSummaryResponse>> list(
            @RequestParam(name = "loadable", required = false, defaultValue = "false") boolean loadable) {
        return ResponseEntity.ok(loadable ? paavuService.listLoadable() : paavuService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaavuDetailResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(paavuService.getDetail(id));
    }

    @PostMapping
    public ResponseEntity<PaavuDetailResponse> create(@RequestBody CreatePaavuRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paavuService.create(request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PaavuDetailResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody PaavuStatusRequest request) {
        return ResponseEntity.ok(paavuService.updateStatus(id, request.getStatus()));
    }

    @PostMapping("/{id}/yarn-receipts")
    public ResponseEntity<YarnReceipt> addReceipt(
            @PathVariable Long id,
            @RequestBody YarnReceiptRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paavuService.addReceipt(id, request));
    }
}
