package com.cosmocats.cosmo_cats.service;

import com.cosmocats.cosmo_cats.avro.OrderItemEvent;
import com.cosmocats.cosmo_cats.avro.OrderPlacedEvent;
import com.cosmocats.cosmo_cats.dto.OrderItemRequest;
import com.cosmocats.cosmo_cats.dto.OrderRequest;
import com.cosmocats.cosmo_cats.exception.ProductNotFoundException;
import com.cosmocats.cosmo_cats.kafka.OrderProducer;
import com.cosmocats.cosmo_cats.repository.ProductRepository;
import com.cosmocats.cosmo_cats.repository.entity.ProductEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderPlacementService {

    private final ProductRepository productRepository;
    private final OrderProducer orderProducer;

    public OrderPlacementService(ProductRepository productRepository, OrderProducer orderProducer) {
        this.productRepository = productRepository;
        this.orderProducer = orderProducer;
    }

    // readOnly-транзакція потрібна, щоб підвантажити LAZY-категорію товару
    @Transactional(readOnly = true)
    public UUID placeOrder(OrderRequest request) {
        UUID orderId = UUID.randomUUID();
        BigDecimal total = BigDecimal.ZERO;
        Set<String> catNames = new LinkedHashSet<>();
        List<OrderItemEvent> items = new ArrayList<>();

        for (OrderItemRequest item : request.items()) {
            ProductEntity product = productRepository.findByPublicId(item.productId())
                    .orElseThrow(() -> new ProductNotFoundException(item.productId()));
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.quantity())));
            catNames.add(product.getCategory().getName());
            items.add(OrderItemEvent.newBuilder()
                    .setProductId(item.productId().toString())
                    .setQuantity(item.quantity())
                    .build());
        }

        OrderPlacedEvent event = OrderPlacedEvent.newBuilder()
                .setOrderId(orderId.toString())
                .setItems(items)
                .setTotalAmount(total.setScale(2, RoundingMode.HALF_UP))
                .setCatNames(new ArrayList<>(catNames))
                .build();
        orderProducer.sendOrder(event);
        return orderId;
    }
}