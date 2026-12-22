package com.example.ecommerce.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Order(
    UUID orderId,
    UUID basketId,
    long customerId,
    List<OrderItem> items,
    String promotionCode,
    Money subtotal,
    Money discountAmount,
    Money totalPrice,
    Instant createdAt) {
  public Order {
    items = List.copyOf(items);
  }

  public static Order from(Basket basket, Instant now) {
    basket.requireCheckoutReady();
    return new Order(
        UUID.randomUUID(),
        basket.basketId(),
        basket.customer().customerId(),
        basket.items().stream().map(OrderItem::snapshot).toList(),
        basket.promotion() == null ? null : basket.promotion().name(),
        basket.subtotal(),
        basket.discountAmount(),
        basket.totalPrice(),
        now);
  }
}
