package com.cosmocats.cosmo_cats.kafka;

import com.cosmocats.cosmo_cats.avro.OrderItemEvent;
import com.cosmocats.cosmo_cats.avro.OrderPlacedEvent;
import com.cosmocats.cosmo_cats.domain.CartItem;
import com.cosmocats.cosmo_cats.domain.Order;
import com.cosmocats.cosmo_cats.domain.OrderStatus;
import com.cosmocats.cosmo_cats.service.OrderService;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringJUnitConfig
@TestPropertySource(properties = "app.kafka.topics.order-placed=order-placed-consumer-test")
@EmbeddedKafka(partitions = 1, topics = "order-placed-consumer-test")
class OrderConsumerTest {

    private static final String TOPIC = "order-placed-consumer-test";
    private static final String REGISTRY_URL = "mock://order-consumer-test";

    @Configuration
    @EnableKafka
    static class Config {

        @Bean
        OrderService orderService() {
            return Mockito.mock(OrderService.class);
        }

        @Bean
        OrderConsumer orderConsumer(OrderService orderService) {
            return new OrderConsumer(orderService);
        }

        @Bean
        ConsumerFactory<String, OrderPlacedEvent> consumerFactory(EmbeddedKafkaBroker broker) {
            Map<String, Object> props = new HashMap<>();
            props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
            props.put(ConsumerConfig.GROUP_ID_CONFIG, "consumer-test-" + UUID.randomUUID());
            props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
            props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
            props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class);
            props.put("schema.registry.url", REGISTRY_URL);
            props.put("specific.avro.reader", true);
            return new DefaultKafkaConsumerFactory<>(props);
        }

        // ім'я бина kafkaListenerContainerFactory - те, яке шукає @KafkaListener за замовчуванням
        @Bean
        ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> kafkaListenerContainerFactory(
                ConsumerFactory<String, OrderPlacedEvent> consumerFactory) {
            ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();
            factory.setConsumerFactory(consumerFactory);
            return factory;
        }
    }

    @Autowired
    private EmbeddedKafkaBroker broker;

    @Autowired
    private OrderService orderService;

    @Test
    void consumeOrder_savesOrderFromEvent() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        OrderPlacedEvent event = OrderPlacedEvent.newBuilder()
                .setOrderId(orderId.toString())
                .setItems(List.of(OrderItemEvent.newBuilder()
                        .setProductId(productId.toString())
                        .setQuantity(2)
                        .build()))
                .setTotalAmount(new BigDecimal("30.00"))
                .setCatNames(List.of("Yarn"))
                .build();

        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer.class);
        producerProps.put("schema.registry.url", REGISTRY_URL);
        KafkaTemplate<String, OrderPlacedEvent> template =
                new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));

        template.send(TOPIC, event.getOrderId(), event).get(15, TimeUnit.SECONDS);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderService, timeout(15_000)).create(captor.capture());
        Order saved = captor.getValue();
        assertThat(saved.id()).isEqualTo(orderId);
        assertThat(saved.items()).containsExactly(new CartItem(productId, 2));
        assertThat(saved.status()).isEqualTo(OrderStatus.PENDING);
    }
}