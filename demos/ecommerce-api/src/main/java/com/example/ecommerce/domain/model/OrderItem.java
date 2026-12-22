package com.example.ecommerce.domain.model;

public record OrderItem(String productCode, String name, Money unitPrice, int quantity) {
  public static OrderItem snapshot(BasketItem item) {
    return new OrderItem(
        item.product().productCode(),
        item.product().name(),
        item.product().fullPrice(),
        item.quantity());
  }

  public Money lineTotal() {
    return unitPrice.times(quantity);
  }
}
