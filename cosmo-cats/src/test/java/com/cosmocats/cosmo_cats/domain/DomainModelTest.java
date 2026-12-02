package com.cosmocats.cosmo_cats.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainModelTest {

    private final UUID id = UUID.randomUUID();

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectCartItemWithQuantityBelowOne(int quantity) {
        assertThatThrownBy(() -> new CartItem(id, quantity))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // межа: кількість 1 ще дозволена
    @Test
    void shouldAcceptCartItemWithQuantityOne() {
        assertThatNoException().isThrownBy(() -> new CartItem(id, 1));
    }

    @Test
    void shouldRejectOrderWithoutItems() {
        assertThatThrownBy(() -> new Order(id, List.of(), OrderStatus.PENDING, Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one item");
    }

    @Test
    void shouldAcceptOrderWithOneItem() {
        List<CartItem> items = List.of(new CartItem(id, 1));

        assertThatNoException()
                .isThrownBy(() -> new Order(id, items, OrderStatus.PENDING, Instant.now()));
    }
}