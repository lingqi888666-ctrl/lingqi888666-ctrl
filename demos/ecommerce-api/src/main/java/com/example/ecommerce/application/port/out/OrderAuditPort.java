package com.example.ecommerce.application.port.out;

import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.Order;

public interface OrderAuditPort {
  /** Implementations must contain logging failures; committed orders must still return success. */
  void basketEvent(String event, Basket basket);

  void successfulCheckout(Order order);
}
