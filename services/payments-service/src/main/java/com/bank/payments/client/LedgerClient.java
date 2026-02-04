package com.bank.payments.client;

import com.bank.payments.dto.LedgerEntryRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LedgerClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public LedgerClient(RestTemplate restTemplate, @Value("${services.ledger-base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void createEntry(LedgerEntryRequest request, String token) {
        restTemplate.postForEntity(
                baseUrl + "/ledger",
                entity(request, token),
                Void.class
        );
    }

    private HttpEntity<LedgerEntryRequest> entity(LedgerEntryRequest request, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        return new HttpEntity<>(request, headers);
    }
}
