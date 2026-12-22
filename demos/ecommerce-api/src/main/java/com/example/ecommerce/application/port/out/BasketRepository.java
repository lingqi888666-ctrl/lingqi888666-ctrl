package com.example.ecommerce.application.port.out;

import com.example.ecommerce.domain.model.Basket;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public interface BasketRepository {
  Basket save(Basket basket);

  Optional<Basket> findById(UUID basketId);

  /** Executes a complete use case exclusively for this basket; missing IDs must fail. */
  <T> T withLock(UUID basketId, Supplier<T> operation);
}
