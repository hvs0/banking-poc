package com.banking.poc.system2.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.banking.poc.system2.dto.ProcessRequest;
import com.banking.poc.system2.dto.ProcessResponse;
import com.banking.poc.system2.model.Transaction;
import com.banking.poc.system2.repository.TransactionRepository;
import com.banking.poc.system2.service.CoreService;

@RestController
public class CoreController {
    private final CoreService service;
    private final TransactionRepository txRepo;

    public CoreController(CoreService service, TransactionRepository txRepo) {
        this.service = service;
        this.txRepo = txRepo;
    }

    @PostMapping("/process")
    public ResponseEntity<ProcessResponse> process(Authentication auth, @RequestBody ProcessRequest req) {
        ProcessResponse resp = service.process(auth.getName(), req);
        return ResponseEntity.ok(resp);
    }

    // CUSTOMER: own transactions
    @GetMapping("/me/transactions")
    public List<Transaction> myTransactions(Authentication auth) {
        return txRepo.findByUsername(auth.getName());
    }

    // ADMIN: all transactions
    @GetMapping("/admin/transactions")
    public List<Transaction> all() {
        return txRepo.findAll();
    }
}
