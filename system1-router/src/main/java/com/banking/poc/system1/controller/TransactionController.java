package com.banking.poc.system1.controller;

import com.banking.poc.system1.dto.TransactionRequest;
import com.banking.poc.system1.dto.TransactionResponse;
import com.banking.poc.system1.service.RouterService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {

    private final RouterService router;

    public TransactionController(RouterService router) {
        this.router = router;
    }

    @PostMapping("/transaction")
    public ResponseEntity<TransactionResponse> process(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse resp = router.route(request);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/health")
    public String health() {
        return "system1-router: OK";
    }
}
