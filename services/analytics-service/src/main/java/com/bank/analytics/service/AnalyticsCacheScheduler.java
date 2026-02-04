package com.bank.analytics.service;

import com.bank.analytics.security.JwtService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AnalyticsCacheScheduler {
    private final AggregateService aggregateService;
    private final JwtService jwtService;

    public AnalyticsCacheScheduler(AggregateService aggregateService, JwtService jwtService) {
        this.aggregateService = aggregateService;
        this.jwtService = jwtService;
    }

    @Scheduled(fixedDelayString = "${analytics.cache-refresh-ms:30000}")
    public void refresh() {
        aggregateService.refresh(jwtService.serviceToken());
    }
}
