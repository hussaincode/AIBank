package com.bank.analytics.service;

import com.bank.analytics.model.AggregateMetric;
import com.bank.analytics.repository.AggregateMetricRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Service
public class AggregateService {
    private final AggregateMetricRepository repository;
    private final AnalyticsFetcher fetcher;
    private final long ttlSeconds;

    public AggregateService(AggregateMetricRepository repository,
                            AnalyticsFetcher fetcher,
                            @Value("${analytics.cache-ttl-seconds}") long ttlSeconds) {
        this.repository = repository;
        this.fetcher = fetcher;
        this.ttlSeconds = ttlSeconds;
    }

    public Map<String, Double> getOrRefresh(String token) {
        var now = Instant.now();
        var totalBalance = repository.findById("totalBalance").orElse(null);
        if (totalBalance == null || isStale(totalBalance.getUpdatedAt(), now)) {
            var fresh = fetcher.compute(token);
            saveAll(fresh, now);
            return fresh;
        }
        return Map.of(
                "totalBalance", totalBalance.getMetricValue(),
                "totalLoan", repository.findById("totalLoan").map(AggregateMetric::getMetricValue).orElse(0.0),
                "totalDailyLimit", repository.findById("totalDailyLimit").map(AggregateMetric::getMetricValue).orElse(0.0)
        );
    }

    public void refresh(String token) {
        var fresh = fetcher.compute(token);
        saveAll(fresh, Instant.now());
    }

    private void saveAll(Map<String, Double> data, Instant now) {
        save("totalBalance", data.getOrDefault("totalBalance", 0.0), now);
        save("totalLoan", data.getOrDefault("totalLoan", 0.0), now);
        save("totalDailyLimit", data.getOrDefault("totalDailyLimit", 0.0), now);
    }

    private void save(String key, Double value, Instant now) {
        AggregateMetric m = new AggregateMetric();
        m.setMetricKey(key);
        m.setMetricValue(value);
        m.setUpdatedAt(now);
        repository.save(m);
    }

    private boolean isStale(Instant updated, Instant now) {
        if (updated == null) return true;
        return Duration.between(updated, now).getSeconds() > ttlSeconds;
    }
}
