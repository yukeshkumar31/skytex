package com.skytex.controller;

import com.skytex.service.BillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @GetMapping
    public ResponseEntity<List<BillResponse>> list(
            @RequestParam(name = "customer_id", required = false) Long customerId) {
        return ResponseEntity.ok(billService.list(customerId));
    }

    @GetMapping("/eligible")
    public ResponseEntity<List<PaavuMetersSummaryResponse>> eligible(
            @RequestParam(name = "customer_id") Long customerId) {
        return ResponseEntity.ok(billService.listEligible(customerId));
    }

    @GetMapping("/{billNo}")
    public ResponseEntity<BillResponse> get(@PathVariable String billNo) {
        return ResponseEntity.ok(billService.getByBillNo(billNo));
    }

    @PostMapping
    public ResponseEntity<BillResponse> create(@RequestBody CreateBillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billService.create(request));
    }

    @PostMapping("/{billNo}/issue")
    public ResponseEntity<BillResponse> issue(@PathVariable String billNo) {
        return ResponseEntity.ok(billService.issue(billNo));
    }

    @PostMapping("/{billNo}/sign")
    public ResponseEntity<BillResponse> sign(
            @PathVariable String billNo,
            @RequestBody BillSignRequest request) {
        return ResponseEntity.ok(billService.sign(billNo, request));
    }

    @PostMapping("/{billNo}/approve")
    public ResponseEntity<BillResponse> approve(
            @PathVariable String billNo,
            @RequestBody BillApproveRequest request) {
        return ResponseEntity.ok(billService.approve(billNo, request));
    }

    @PostMapping("/{billNo}/payments")
    public ResponseEntity<BillResponse> addPayment(
            @PathVariable String billNo,
            @RequestBody CreateBillPaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(billService.addPayment(billNo, request));
    }

    @PostMapping("/{billNo}/payments/{paymentId}/reconcile")
    public ResponseEntity<BillResponse> reconcilePayment(
            @PathVariable String billNo,
            @PathVariable Long paymentId) {
        return ResponseEntity.ok(billService.reconcilePayment(billNo, paymentId));
    }
}
