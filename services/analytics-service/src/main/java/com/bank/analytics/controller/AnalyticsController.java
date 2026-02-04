package com.bank.analytics.controller;

import com.bank.analytics.security.JwtService;
import com.bank.analytics.service.AggregateService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    static class PageResult {
        public int page;
        public int size;
        public int total;
        public List<Map<String, Object>> results;
    }

    private final RestTemplate restTemplate;
    private final JwtService jwtService;
    private final AggregateService aggregateService;

    @Value("${services.accounts-base-url}")
    private String accountsUrl;
    @Value("${services.loans-base-url}")
    private String loansUrl;
    @Value("${services.limits-base-url}")
    private String limitsUrl;
    @Value("${services.payments-base-url}")
    private String paymentsUrl;
    @Value("${services.kyc-base-url}")
    private String kycUrl;
    @Value("${services.cards-base-url}")
    private String cardsUrl;
    @Value("${services.fraud-base-url}")
    private String fraudUrl;
    @Value("${services.reports-base-url}")
    private String reportsUrl;
    @Value("${services.audit-base-url}")
    private String auditUrl;
    @Value("${services.ledger-base-url}")
    private String ledgerUrl;

    public AnalyticsController(RestTemplate restTemplate, JwtService jwtService, AggregateService aggregateService) {
        this.restTemplate = restTemplate;
        this.jwtService = jwtService;
        this.aggregateService = aggregateService;
    }

    private void audit(String action, String resourceType, String resourceId, String token) {
        try {
            var headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(token);
            var body = new HashMap<String, Object>();
            body.put("actorId", 0);
            body.put("action", action);
            body.put("resourceType", resourceType);
            body.put("resourceId", resourceId);
            restTemplate.postForEntity(auditUrl + "/audit", new HttpEntity<>(body, headers), Void.class);
        } catch (Exception ignored) {
        }
    }

    @GetMapping("/summary")
    public Map<String, Object> summary(@RequestHeader(value = "Authorization", required = false) String auth) {
        String token = tokenOrService(auth);
        if (!isAdmin(authentication)) {
            return;
        }
        if (!isAdmin(authentication)) {
            PageResult denied = new PageResult();
            denied.page = page;
            denied.size = size;
            denied.total = 0;
            denied.results = List.of();
            return denied;
        }
        double totalBalance = sumDouble(getList(accountsUrl + "/accounts?userId=1", token), "balance");
        double totalLoan = sumDouble(getList(loansUrl + "/loans?userId=1", token), "principal");
        double totalDailyLimit = sumDouble(getList(limitsUrl + "/limits?accountId=1", token), "dailyLimit");
        audit("SUMMARY", "ANALYTICS", "summary", token);
        Map<String, Object> out = new HashMap<>();
        out.put("totalBalance", totalBalance);
        out.put("totalLoan", totalLoan);
        out.put("totalDailyLimit", totalDailyLimit);
        return out;
    }

    @GetMapping("/search")
    public PageResult search(@RequestParam String query,
                             @RequestParam(required = false) Long userId,
                             @RequestParam(required = false) Long accountId,
                             @RequestParam(required = false) String fromDate,
                             @RequestParam(required = false) String toDate,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "20") int size,
                             @RequestHeader(value = "Authorization", required = false) String auth,
                             Authentication authentication) {
        String token = tokenOrService(auth);
        if (!isAdmin(authentication)) {
            return;
        }
        if (!isAdmin(authentication)) {
            PageResult denied = new PageResult();
            denied.page = page;
            denied.size = size;
            denied.total = 0;
            denied.results = List.of();
            return denied;
        }
        List<Map<String, Object>> all = new ArrayList<>();
        all.addAll(tag("accounts", filter(getList(accountsUrl + "/accounts?userId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("loans", filter(getList(loansUrl + "/loans?userId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("limits", filter(getList(limitsUrl + "/limits?accountId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("payments", filter(getList(paymentsUrl + "/payments?fromAccountId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("kyc", filter(getList(kycUrl + "/kyc?userId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("cards", filter(getList(cardsUrl + "/cards?userId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("fraud", filter(getList(fraudUrl + "/fraud?transactionId=tx", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("reports", filter(getList(reportsUrl + "/reports?userId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("audit", filter(getList(auditUrl + "/audit?actorId=1", token), query, userId, accountId, fromDate, toDate)));
        all.addAll(tag("ledger", filter(getList(ledgerUrl + "/ledger?accountId=1", token), query, userId, accountId, fromDate, toDate)));

        PageResult out = new PageResult();
        out.page = page;
        out.size = size;
        out.total = all.size();
        int start = Math.max(0, (page - 1) * size);
        int end = Math.min(all.size(), start + size);
        out.results = start >= end ? List.of() : all.subList(start, end);

        audit("SEARCH", "ANALYTICS", query, token);
        return out;
    }


    @PostMapping("/audit")
    public void auditEvent(@RequestBody Map<String, String> payload,
                           @RequestHeader(value = "Authorization", required = false) String auth,
                           Authentication authentication) {
        String token = tokenOrService(auth);
        if (!isAdmin(authentication)) {
            return;
        }
        if (!isAdmin(authentication)) {
            PageResult denied = new PageResult();
            denied.page = page;
            denied.size = size;
            denied.total = 0;
            denied.results = List.of();
            return denied;
        }
        String action = payload.getOrDefault("action", "EXPORT");
        String resourceType = payload.getOrDefault("resourceType", "UI");
        String resourceId = payload.getOrDefault("resourceId", "export");
        audit(action, resourceType, resourceId, token);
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


    private List<Map<String, Object>> filter(List<Map<String, Object>> list, String query, Long userId, Long accountId, String fromDate, String toDate) {
        String q = query == null ? "" : query.toLowerCase();
        return list.stream()
                .filter(m -> q.isBlank() || m.values().stream().anyMatch(v -> v != null && v.toString().toLowerCase().contains(q)))
                .filter(m -> userId == null || String.valueOf(m.getOrDefault("userId", m.getOrDefault("actorId", ""))).equals(String.valueOf(userId)))
                .filter(m -> accountId == null || String.valueOf(m.getOrDefault("accountId", m.getOrDefault("fromAccountId", ""))).equals(String.valueOf(accountId)))
                .filter(m -> inDateRange(m.get("createdAt"), fromDate, toDate))
                .collect(Collectors.toList());
    }

    
    private boolean inDateRange(Object value, String fromDate, String toDate) {
        try {
            if (value == null) return true;
            String s = value.toString();
            if (fromDate == null && toDate == null) return true;
            java.time.Instant v = java.time.Instant.parse(s);
            if (fromDate != null) {
                java.time.Instant f = java.time.Instant.parse(fromDate);
                if (v.isBefore(f)) return false;
            }
            if (toDate != null) {
                java.time.Instant t = java.time.Instant.parse(toDate);
                if (v.isAfter(t)) return false;
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    private List<Map<String, Object>> tag(String service, List<Map<String, Object>> list) {
        return list.stream().map(m -> {
            m.put("_service", service);
            return m;
        }).collect(Collectors.toList());
    }


    private boolean isAdmin(Authentication auth) {
        if (auth == null) return false;
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private String tokenOrService(String auth) {
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring("Bearer ".length());
        }
        return jwtService.serviceToken();
    }
}
