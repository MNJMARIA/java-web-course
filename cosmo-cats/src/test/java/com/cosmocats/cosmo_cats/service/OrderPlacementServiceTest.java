package com.cosmocats.cosmo_cats.service;

import com.cosmocats.cosmo_cats.avro.OrderPlacedEvent;
import com.cosmocats.cosmo_cats.dto.OrderItemRequest;
import com.cosmocats.cosmo_cats.dto.OrderRequest;
import com.cosmocats.cosmo_cats.exception.ProductNotFoundException;
import com.cosmocats.cosmo_cats.kafka.OrderProducer;
import com.cosmocats.cosmo_cats.repository.ProductRepository;
import com.cosmocats.cosmo_cats.repository.entity.CategoryEntity;
import com.cosmocats.cosmo_cats.repository.entity.ProductEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderPlacementServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderProducer orderProducer;

    @InjectMocks
    private OrderPlacementService service;

    @Test
    void placeOrder_sendsEventWithTotalAndDistinctCategoryNames() {
        UUID yarnId = UUID.randomUUID();
        UUID milkId = UUID.randomUUID();
        UUID yarn2Id = UUID.randomUUID();
        when(productRepository.findByPublicId(yarnId)).thenReturn(Optional.of(product(yarnId, "10.50", "Yarn")));
        when(productRepository.findByPublicId(milkId)).thenReturn(Optional.of(product(milkId, "4.25", "Milk")));
        when(productRepository.findByPublicId(yarn2Id)).thenReturn(Optional.of(product(yarn2Id, "5.00", "Yarn")));

        UUID orderId = service.placeOrder(new OrderRequest(List.of(
                new OrderItemRequest(yarnId, 2),
                new OrderItemRequest(milkId, 3),
                new OrderItemRequest(yarn2Id, 1))));

        ArgumentCaptor<OrderPlacedEvent> captor = ArgumentCaptor.forClass(OrderPlacedEvent.class);
        verify(orderProducer).sendOrder(captor.capture());
        OrderPlacedEvent event = captor.getValue();
        assertThat(event.getOrderId()).isEqualTo(orderId.toString());
        assertThat(event.getTotalAmount()).isEqualByComparingTo("38.75");
        assertThat(event.getCatNames()).containsExactly("Yarn", "Milk");
        assertThat(event.getItems()).hasSize(3);
    }

    @Test
    void placeOrder_whenProductMissing_throwsAndSendsNothing() {
        UUID missingId = UUID.randomUUID();
        when(productRepository.findByPublicId(missingId)).thenReturn(Optional.empty());
        OrderRequest request = new OrderRequest(List.of(new OrderItemRequest(missingId, 1)));

        assertThatThrownBy(() -> service.placeOrder(request)).isInstanceOf(ProductNotFoundException.class);

        verifyNoInteractions(orderProducer);
    }

    private static ProductEntity product(UUID publicId, String price, String categoryName) {
        CategoryEntity category = new CategoryEntity();
        category.setName(categoryName);
        ProductEntity product = new ProductEntity();
        product.setPublicId(publicId);
        product.setPrice(new BigDecimal(price));
        product.setCategory(category);
        return product;
    }
}