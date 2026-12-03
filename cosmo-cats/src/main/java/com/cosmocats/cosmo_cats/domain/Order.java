package com.cosmocats.cosmo_cats.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Order(
        UUID id,
        List<CartItem> items,
        OrderStatus status,
        Instant createdAt
) {
    public Order {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item.");
        }
    }
}
