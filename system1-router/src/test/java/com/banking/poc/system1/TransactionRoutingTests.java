package com.banking.poc.system1;

import com.banking.poc.system1.dto.TransactionRequest;
import com.banking.poc.system1.dto.TransactionResponse;
import org.junit.jupiter.api.Test;                     
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TransactionRoutingTests {

    @LocalServerPort int port;
    @Autowired TestRestTemplate rest;

    private HttpHeaders auth(String u, String p) {
        HttpHeaders h = new HttpHeaders();
        h.setBasicAuth(u, p);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @Test
    void declineUnsupportedCardRange() {
        TransactionRequest req = new TransactionRequest();
        req.setCardNumber("5100123412341234");
        req.setPin("1234");
        req.setAmount(10);
        req.setType("topup");

        ResponseEntity<TransactionResponse> resp = rest.exchange(
            "http://localhost:"+port+"/transaction",
            HttpMethod.POST,
            new HttpEntity<>(req, auth("alice","1234")),
            TransactionResponse.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().getStatus()).isEqualTo("FAILED");   // matches your RouterService
        assertThat(resp.getBody().getMessage()).contains("Card range");
    }
}
