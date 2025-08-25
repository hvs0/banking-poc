package com.banking.poc.system1.service;

import com.banking.poc.system1.dto.TransactionRequest;
import com.banking.poc.system1.dto.TransactionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class RouterService {

    private final WebClient coreClient;
    private final String processPath;

    public RouterService(WebClient coreClient,
                         @Value("${core.process-path}") String processPath) {
        this.coreClient = coreClient;
        this.processPath = processPath;
    }

    public TransactionResponse route(TransactionRequest req) {
        // simple routing rule: cards starting with "4" → System 2
        if (!req.getCardNumber().startsWith("4")) {
            TransactionResponse r = new TransactionResponse();
            r.setStatus("FAILED");
            r.setMessage("Unsupported issuer (router only forwards cards starting with 4)");
            r.setNewBalance(null);
            return r;
        }

        // forward to System 2: POST /process
        return coreClient.post()
                .uri(processPath)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(TransactionResponse.class)
                .block(); // blocking is fine here since controller is MVC
    }
}
