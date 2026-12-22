package com.example.ecommerce.infrastructure.logging;

import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Slf4jOrderAuditAdapter implements OrderAuditPort {
  private static final Logger LOG = LoggerFactory.getLogger(Slf4jOrderAuditAdapter.class);

  public void basketEvent(String event, Basket basket) {
    try {
      LOG.info(
          "event={} basketId={} customerId={} result=SUCCESS totalPrice={}",
          event,
          basket.basketId(),
          basket.customer().customerId(),
          basket.totalPrice().amount());
    } catch (RuntimeException ignored) {
      /* Audit failure cannot reverse a committed change. */
    }
  }

  public void successfulCheckout(Order order) {
    try {
      LOG.info(
          "event=BASKET_CHECKOUT_SUCCESS basketId={} orderId={} customerId={} result=SUCCESS totalPrice={}",
          order.basketId(),
          order.orderId(),
          order.customerId(),
          order.totalPrice().amount());
    } catch (RuntimeException ignored) {
      /* Payment and order have already committed. */
    }
  }
}
