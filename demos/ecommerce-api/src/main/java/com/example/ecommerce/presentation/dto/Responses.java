package com.example.ecommerce.presentation.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class Responses {
  private Responses() {}

  public record ProductResponse(String productCode, String name, BigDecimal fullPrice) {}

  public record ItemResponse(
      String productCode, String name, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {}

  public record BasketResponse(
      UUID basketId,
      long customerId,
      List<ItemResponse> items,
      String promotionCode,
      BigDecimal subtotal,
      BigDecimal discountAmount,
      BigDecimal totalPrice,
      String status) {}

  public record OrderResponse(
      UUID orderId,
      UUID basketId,
      long customerId,
      List<ItemResponse> items,
      String promotionCode,
      BigDecimal subtotal,
      BigDecimal discountAmount,
      BigDecimal totalPrice,
      String status,
      Instant createdAt) {}

  public record FieldError(String field, String message) {}

  public record ApiError(
      Instant timestamp,
      int status,
      String errorCode,
      String message,
      String path,
      String requestId,
      List<FieldError> fieldErrors) {}
}
