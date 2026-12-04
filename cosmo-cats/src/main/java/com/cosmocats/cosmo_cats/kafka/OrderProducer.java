package com.cosmocats.cosmo_cats.kafka;

import com.cosmocats.cosmo_cats.avro.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class OrderProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;
    private final String topic;

    public OrderProducer(KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate,
                         @Value("${app.kafka.topics.order-placed}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public CompletableFuture<SendResult<String, OrderPlacedEvent>> sendOrder(OrderPlacedEvent event) {
        // ключ = id замовлення, тож події одного замовлення потрапляють в одну партицію
        return kafkaTemplate.send(topic, event.getOrderId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send order {}", event.getOrderId(), ex);
                    } else {
                        log.info("Order {} sent to topic {}", event.getOrderId(), topic);
                    }
                });
    }
}