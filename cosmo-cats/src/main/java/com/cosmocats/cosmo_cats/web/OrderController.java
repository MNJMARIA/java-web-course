package com.cosmocats.cosmo_cats.web;

import com.cosmocats.cosmo_cats.dto.OrderAcceptedResponse;
import com.cosmocats.cosmo_cats.dto.OrderRequest;
import com.cosmocats.cosmo_cats.service.OrderPlacementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderPlacementService orderPlacementService;

    public OrderController(OrderPlacementService orderPlacementService) {
        this.orderPlacementService = orderPlacementService;
    }

    @PostMapping
    public ResponseEntity<OrderAcceptedResponse> placeOrder(@Valid @RequestBody OrderRequest request) {
        UUID orderId = orderPlacementService.placeOrder(request);
        // 202: замовлення прийнято, збережеться асинхронно через Kafka
        return ResponseEntity.accepted().body(new OrderAcceptedResponse(orderId));
    }
}