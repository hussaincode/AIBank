package com.bank.payments.client;

import com.bank.payments.dto.AmountRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class AccountsClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public AccountsClient(RestTemplate restTemplate, @Value("${services.accounts-base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void debit(Long accountId, AmountRequest request, String token) {
        restTemplate.postForEntity(
                baseUrl + "/accounts/" + accountId + "/debit",
                entity(request, token),
                Void.class
        );
    }

    public void credit(Long accountId, AmountRequest request, String token) {
        restTemplate.postForEntity(
                baseUrl + "/accounts/" + accountId + "/credit",
                entity(request, token),
                Void.class
        );
    }

    private HttpEntity<AmountRequest> entity(AmountRequest request, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        return new HttpEntity<>(request, headers);
    }
}
