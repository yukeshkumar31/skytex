package com.skytex.controller;

import com.skytex.entity.BankAccount;
import com.skytex.service.BankAccountService;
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
@RequestMapping("/api/bank-accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @GetMapping
    public ResponseEntity<List<BankAccount>> list() {
        return ResponseEntity.ok(bankAccountService.list());
    }

    @PostMapping
    public ResponseEntity<BankAccount> create(@RequestBody CreateBankAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bankAccountService.create(request));
    }

    @PostMapping("/{id}/default")
    public ResponseEntity<BankAccount> setDefault(@PathVariable Long id) {
        return ResponseEntity.ok(bankAccountService.setDefault(id));
    }
}
