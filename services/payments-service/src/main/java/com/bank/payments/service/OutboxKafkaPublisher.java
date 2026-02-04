package com.bank.payments.service;

import com.bank.payments.model.OutboxEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OutboxKafkaPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public OutboxKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                @Value("${outbox.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publish(OutboxEvent event) {
        String key = event.getAggregateType() + ":" + event.getAggregateId();
        kafkaTemplate.send(topic, key, event.getPayload());
    }
}
