package com.bank.analytics.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsFetcher {
    private final RestTemplate restTemplate;

    @Value("${services.accounts-base-url}")
    private String accountsUrl;
    @Value("${services.loans-base-url}")
    private String loansUrl;
    @Value("${services.limits-base-url}")
    private String limitsUrl;

    public AnalyticsFetcher(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, Double> compute(String token) {
        double totalBalance = sumDouble(getList(accountsUrl + "/accounts?userId=1", token), "balance");
        double totalLoan = sumDouble(getList(loansUrl + "/loans?userId=1", token), "principal");
        double totalDailyLimit = sumDouble(getList(limitsUrl + "/limits?accountId=1", token), "dailyLimit");
        Map<String, Double> out = new HashMap<>();
        out.put("totalBalance", totalBalance);
        out.put("totalLoan", totalLoan);
        out.put("totalDailyLimit", totalDailyLimit);
        return out;
    }

    private List<Map<String, Object>> getList(String url, String token) {
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        var entity = new HttpEntity<>(headers);
        var res = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, entity, List.class);
        return res.getBody();
    }

    private double sumDouble(List<Map<String, Object>> list, String field) {
        if (list == null) return 0;
        return list.stream()
                .map(m -> m.get(field))
                .filter(v -> v != null)
                .mapToDouble(v -> Double.parseDouble(v.toString()))
                .sum();
    }
}
