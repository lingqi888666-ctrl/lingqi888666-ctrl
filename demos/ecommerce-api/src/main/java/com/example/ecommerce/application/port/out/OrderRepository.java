package com.example.ecommerce.application.port.out;

import com.example.ecommerce.domain.model.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
  Order save(Order order);

  Optional<Order> findById(UUID orderId);

  List<Order> findAll();
}
