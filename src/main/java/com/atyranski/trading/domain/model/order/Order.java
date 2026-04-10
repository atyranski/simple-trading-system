package com.atyranski.trading.domain.model.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Order {

    private UUID id;
    private String userId;
    private OrderStatus status;
    private List<OrderItem> items;
    private Instant createdAt;
    private Instant updatedAt;

}
