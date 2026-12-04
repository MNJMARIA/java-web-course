package com.cosmocats.cosmo_cats.kafka;

import com.cosmocats.cosmo_cats.avro.OrderPlacedEvent;
import com.cosmocats.cosmo_cats.domain.CartItem;
import com.cosmocats.cosmo_cats.domain.Order;
import com.cosmocats.cosmo_cats.domain.OrderStatus;
import com.cosmocats.cosmo_cats.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final OrderService orderService;

    public OrderConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = "${app.kafka.topics.order-placed}")
    public void consumeOrder(OrderPlacedEvent event) {
        List<CartItem> items = event.getItems().stream()
                .map(item -> new CartItem(UUID.fromString(item.getProductId()), item.getQuantity()))
                .toList();
        Order order = new Order(UUID.fromString(event.getOrderId()), items, OrderStatus.PENDING, Instant.now());
        orderService.create(order);
        log.info("Order {} saved", event.getOrderId());
    }
}