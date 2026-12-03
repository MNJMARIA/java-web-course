package com.cosmocats.cosmo_cats.domain;

import java.util.UUID;

public record CartItem(
        UUID productId,
        int quantity
) {
    public CartItem {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }
}
