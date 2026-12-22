package com.example.ecommerce.infrastructure.persistence;

import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Basket;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class InMemoryBasketRepository implements BasketRepository {
  private static final class Slot {
    private Basket basket;

    private Slot(Basket basket) {
      this.basket = basket;
    }
  }

  private final Map<UUID, Slot> baskets = new ConcurrentHashMap<>();

  public Basket save(Basket basket) {
    Slot slot = baskets.computeIfAbsent(basket.basketId(), ignored -> new Slot(basket));
    synchronized (slot) {
      slot.basket = basket;
      return basket;
    }
  }

  public Optional<Basket> findById(UUID id) {
    Slot slot = baskets.get(id);
    if (slot == null) return Optional.empty();
    synchronized (slot) {
      return Optional.of(slot.basket);
    }
  }

  public <T> T withLock(UUID id, Supplier<T> operation) {
    Slot slot = baskets.get(id);
    if (slot == null) throw new BusinessException(ErrorCode.BASKET_NOT_FOUND, "Basket not found.");
    synchronized (slot) {
      return operation.get();
    }
  }
}
