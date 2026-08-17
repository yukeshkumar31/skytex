package com.skytex.controller;

import com.skytex.service.DeliveryService;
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
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping
    public ResponseEntity<List<DeliveryChallanResponse>> list() {
        return ResponseEntity.ok(deliveryService.list());
    }

    @GetMapping("/{challanNo}")
    public ResponseEntity<DeliveryChallanResponse> get(@PathVariable String challanNo) {
        return ResponseEntity.ok(deliveryService.getByChallanNo(challanNo));
    }

    @PostMapping
    public ResponseEntity<DeliveryChallanResponse> create(@RequestBody CreateDeliveryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deliveryService.create(request));
    }
}
