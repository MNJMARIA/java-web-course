package com.cosmocats.cosmo_cats.kafka;

import com.cosmocats.cosmo_cats.avro.OrderItemEvent;
import com.cosmocats.cosmo_cats.avro.OrderPlacedEvent;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringJUnitConfig
@EmbeddedKafka(partitions = 1, topics = OrderProducerTest.TOPIC)
class OrderProducerTest {

    static final String TOPIC = "order-placed-producer-test";
    // mock:// - Schema Registry в пам'яті, окремий контейнер не потрібен
    private static final String REGISTRY_URL = "mock://order-producer-test";

    @Configuration
    static class Config {
    }

    @Autowired
    private EmbeddedKafkaBroker broker;

    @Test
    void sendOrder_publishesAvroEventToTopic() throws Exception {
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer.class);
        producerProps.put("schema.registry.url", REGISTRY_URL);
        KafkaTemplate<String, OrderPlacedEvent> template =
                new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));
        OrderProducer producer = new OrderProducer(template, TOPIC);
        OrderPlacedEvent event = event();

        producer.sendOrder(event).get(15, TimeUnit.SECONDS);

        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "producer-test-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class);
        consumerProps.put("schema.registry.url", REGISTRY_URL);
        consumerProps.put("specific.avro.reader", true);

        try (KafkaConsumer<String, OrderPlacedEvent> consumer = new KafkaConsumer<>(consumerProps)) {
            consumer.subscribe(List.of(TOPIC));
            ConsumerRecord<String, OrderPlacedEvent> record = pollOne(consumer);

            assertThat(record.key()).isEqualTo(event.getOrderId());
            assertThat(record.value().getOrderId()).isEqualTo(event.getOrderId());
            assertThat(record.value().getTotalAmount()).isEqualByComparingTo("30.00");
            assertThat(record.value().getCatNames()).containsExactly("Yarn");
            assertThat(record.value().getItems()).hasSize(1);
            assertThat(record.value().getItems().get(0).getQuantity()).isEqualTo(2);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void sendOrder_whenSendFails_returnsFailedFuture() {
        KafkaTemplate<String, OrderPlacedEvent> template = mock(KafkaTemplate.class);
        when(template.send(anyString(), anyString(), any(OrderPlacedEvent.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("boom")));
        OrderProducer producer = new OrderProducer(template, TOPIC);

        CompletableFuture<SendResult<String, OrderPlacedEvent>> result = producer.sendOrder(event());

        assertThatThrownBy(result::get).hasRootCauseMessage("boom");
    }

    private static OrderPlacedEvent event() {
        return OrderPlacedEvent.newBuilder()
                .setOrderId(UUID.randomUUID().toString())
                .setItems(List.of(OrderItemEvent.newBuilder()
                        .setProductId(UUID.randomUUID().toString())
                        .setQuantity(2)
                        .build()))
                .setTotalAmount(new BigDecimal("30.00"))
                .setCatNames(List.of("Yarn"))
                .build();
    }

    private static ConsumerRecord<String, OrderPlacedEvent> pollOne(KafkaConsumer<String, OrderPlacedEvent> consumer) {
        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, OrderPlacedEvent> records = consumer.poll(Duration.ofMillis(500));
            if (!records.isEmpty()) {
                return records.iterator().next();
            }
        }
        throw new AssertionError("No record received from topic " + TOPIC);
    }
}