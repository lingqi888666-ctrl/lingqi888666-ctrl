package com.example.ecommerce.infrastructure.persistence;

import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.domain.model.Order;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryOrderRepository implements OrderRepository {
  private final Map<UUID, Order> orders = new ConcurrentHashMap<>();

  public Order save(Order order) {
    orders.put(order.orderId(), order);
    return order;
  }

  public Optional<Order> findById(UUID id) {
    return Optional.ofNullable(orders.get(id));
  }

  public List<Order> findAll() {
    return orders.values().stream()
        .sorted(Comparator.comparing(Order::createdAt).thenComparing(Order::orderId))
        .toList();
  }
}
