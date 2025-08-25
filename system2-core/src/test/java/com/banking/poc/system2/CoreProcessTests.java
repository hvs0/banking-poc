package com.banking.poc.system2;

import com.banking.poc.system2.dto.ProcessRequest;
import com.banking.poc.system2.dto.ProcessResponse;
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
public class CoreProcessTests {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    private HttpHeaders auth(String u, String p) {
        HttpHeaders h = new HttpHeaders();
        h.setBasicAuth(u, p);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @Test
    void topupSuccess() {
        ProcessRequest req = new ProcessRequest();
        req.card_number = "4000123412341234";
        req.pin = "1234";
        req.amount = 100.0;
        req.type = "topup";

        ResponseEntity<ProcessResponse> resp = rest.exchange(
            "http://localhost:" + port + "/process",
            HttpMethod.POST,
            new HttpEntity<>(req, auth("alice", "1234")),
            ProcessResponse.class
        );

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);

        ProcessResponse body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.status).isEqualTo("APPROVED");
        assertThat(body.newBalance).isNotNull();
    }

    @Test
    void withdrawInsufficientBalance() {
        ProcessRequest req = new ProcessRequest();
        req.card_number = "4000567890123456";
        req.pin = "1234";
        req.amount = 1_000_000.0;
        req.type = "withdraw";

        ResponseEntity<ProcessResponse> resp = rest.exchange(
            "http://localhost:" + port + "/process",
            HttpMethod.POST,
            new HttpEntity<>(req, auth("bob", "1234")),
            ProcessResponse.class
        );

        ProcessResponse body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.status).isEqualTo("DECLINED");
        assertThat(body.reason).contains("Insufficient");
    }

    @Test
    void invalidPinDeclined() {
        ProcessRequest req = new ProcessRequest();
        req.card_number = "4000123412341234";
        req.pin = "9999"; // wrong PIN
        req.amount = 10.0;
        req.type = "topup";

        ResponseEntity<ProcessResponse> resp = rest.exchange(
            "http://localhost:" + port + "/process",
            HttpMethod.POST,
            new HttpEntity<>(req, auth("alice", "1234")),
            ProcessResponse.class
        );

        ProcessResponse body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.status).isEqualTo("DECLINED");
        assertThat(body.reason).contains("PIN");
    }
}
