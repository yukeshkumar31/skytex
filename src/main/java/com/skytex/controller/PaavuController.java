package com.skytex.controller;

import com.skytex.entity.PaavuCut;
import com.skytex.entity.YarnReceipt;
import com.skytex.service.PaavuCutService;
import com.skytex.service.PaavuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
    private final PaavuCutService paavuCutService;

    public PaavuController(PaavuService paavuService, PaavuCutService paavuCutService) {
        this.paavuService = paavuService;
        this.paavuCutService = paavuCutService;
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        paavuService.delete(id);
        return ResponseEntity.noContent().build();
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

    @GetMapping("/{id}/meters")
    public ResponseEntity<PaavuMetersSummaryResponse> meters(@PathVariable Long id) {
        return ResponseEntity.ok(paavuCutService.getMetersSummary(id));
    }

    @GetMapping("/{id}/cuts")
    public ResponseEntity<List<PaavuCut>> listCuts(@PathVariable Long id) {
        return ResponseEntity.ok(paavuCutService.listCuts(id));
    }

    @PostMapping("/{id}/cuts")
    public ResponseEntity<PaavuCut> recordCut(
            @PathVariable Long id,
            @RequestBody CreatePaavuCutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paavuCutService.recordCut(id, request));
    }
}
