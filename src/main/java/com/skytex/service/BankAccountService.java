package com.skytex.service;

import com.skytex.controller.CreateBankAccountRequest;
import com.skytex.entity.BankAccount;
import com.skytex.entity.BankAccountIdSequence;
import com.skytex.repository.BankAccountIdSequenceRepository;
import com.skytex.repository.BankAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final BankAccountIdSequenceRepository bankAccountIdSequenceRepository;

    public BankAccountService(
            BankAccountRepository bankAccountRepository,
            BankAccountIdSequenceRepository bankAccountIdSequenceRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.bankAccountIdSequenceRepository = bankAccountIdSequenceRepository;
    }

    public List<BankAccount> list() {
        return bankAccountRepository.findAllOrdered();
    }

    @Transactional
    public BankAccount create(CreateBankAccountRequest request) {
        String bankName = required(request.getBankName(), "Bank name is required.");
        String accountName = required(request.getAccountName(), "Account name is required.");
        String accountNumber = required(request.getAccountNumber(), "Account number is required.");

        boolean makeDefault = Boolean.TRUE.equals(request.getIsDefault())
                || bankAccountRepository.findAll().isEmpty();
        if (makeDefault) {
            clearDefaults();
        }

        long id = nextId();
        BankAccount account = new BankAccount();
        account.setId(id);
        account.setBankName(bankName);
        account.setAccountName(accountName);
        account.setAccountNumber(accountNumber);
        account.setIfsc(StringUtils.hasText(request.getIfsc()) ? request.getIfsc().trim() : null);
        account.setDefaultAccount(makeDefault);
        account.setCreatedAt(Instant.now());
        return bankAccountRepository.save(account);
    }

    @Transactional
    public BankAccount setDefault(Long id) {
        BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bank account not found."));
        clearDefaults();
        account.setDefaultAccount(true);
        return bankAccountRepository.save(account);
    }

    private void clearDefaults() {
        for (BankAccount existing : bankAccountRepository.findAll()) {
            if (existing.isDefaultAccount()) {
                existing.setDefaultAccount(false);
                bankAccountRepository.save(existing);
            }
        }
    }

    private long nextId() {
        BankAccountIdSequence sequence = bankAccountIdSequenceRepository.lockCurrent()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Bank account ID sequence is not initialized."));
        long value = sequence.getNextValue();
        sequence.setNextValue(value + 1);
        bankAccountIdSequenceRepository.save(sequence);
        return value;
    }

    private String required(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }
}
