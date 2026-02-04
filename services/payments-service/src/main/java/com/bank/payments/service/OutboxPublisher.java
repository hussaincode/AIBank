package com.bank.payments.service;

import com.bank.payments.model.OutboxEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxService outboxService;
    private final OutboxKafkaPublisher kafkaPublisher;

    public OutboxPublisher(OutboxService outboxService, OutboxKafkaPublisher kafkaPublisher) {
        this.outboxService = outboxService;
        this.kafkaPublisher = kafkaPublisher;
    }

    @Scheduled(fixedDelayString = "${outbox.poll-ms:5000}")
    public void publishPending() {
        for (OutboxEvent event : outboxService.pendingBatch()) {
            try {
                                kafkaPublisher.publish(event);
                log.info("Published outbox event {}:{}", event.getEventType(), event.getAggregateId());
                event.setStatus("SENT");
            } catch (Exception ex) {
                event.setStatus("FAILED");
                event.setAttempts((event.getAttempts() == null ? 0 : event.getAttempts()) + 1);
            }
            outboxService.save(event);
        }
    }
}
