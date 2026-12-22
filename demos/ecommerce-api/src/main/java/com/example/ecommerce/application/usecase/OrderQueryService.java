package com.example.ecommerce.application.usecase;

import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Order;
import java.util.List;
import java.util.UUID;

public final class OrderQueryService {
  private final OrderRepository orders;

  public OrderQueryService(OrderRepository orders) {
    this.orders = orders;
  }

  public List<Order> findAll() {
    return orders.findAll();
  }

  public Order find(UUID id) {
    return orders
        .findById(id)
        .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found."));
  }
}
