package com.example.ecommerce.presentation.mapper;

import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.Order;
import com.example.ecommerce.domain.model.Product;
import com.example.ecommerce.presentation.dto.Responses.BasketResponse;
import com.example.ecommerce.presentation.dto.Responses.ItemResponse;
import com.example.ecommerce.presentation.dto.Responses.OrderResponse;
import com.example.ecommerce.presentation.dto.Responses.ProductResponse;

public final class ResponseMapper {
  private ResponseMapper() {}

  public static ProductResponse product(Product p) {
    return new ProductResponse(p.productCode(), p.name(), p.fullPrice().amount());
  }

  public static BasketResponse basket(Basket b) {
    return new BasketResponse(
        b.basketId(),
        b.customer().customerId(),
        b.items().stream()
            .map(
                i ->
                    new ItemResponse(
                        i.product().productCode(),
                        i.product().name(),
                        i.product().fullPrice().amount(),
                        i.quantity(),
                        i.lineTotal().amount()))
            .toList(),
        b.promotion() == null ? null : b.promotion().name(),
        b.subtotal().amount(),
        b.discountAmount().amount(),
        b.totalPrice().amount(),
        b.status().name());
  }

  public static OrderResponse order(Order o) {
    return new OrderResponse(
        o.orderId(),
        o.basketId(),
        o.customerId(),
        o.items().stream()
            .map(
                i ->
                    new ItemResponse(
                        i.productCode(),
                        i.name(),
                        i.unitPrice().amount(),
                        i.quantity(),
                        i.lineTotal().amount()))
            .toList(),
        o.promotionCode(),
        o.subtotal().amount(),
        o.discountAmount().amount(),
        o.totalPrice().amount(),
        "PAID",
        o.createdAt());
  }
}
