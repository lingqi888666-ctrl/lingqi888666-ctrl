package com.example.ecommerce.application.usecase;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.application.port.out.PaymentGateway;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.Order;
import com.example.ecommerce.domain.model.Promotion;
import java.time.Clock;
import java.util.UUID;

/** Coordinates the use case; knows no Spring, HTTP, Map or payment implementation. */
public final class CheckoutService {
  private final BasketRepository baskets;
  private final OrderRepository orders;
  private final PaymentGateway payments;
  private final OrderAuditPort audit;
  private final Clock clock;

  public CheckoutService(
      BasketRepository baskets,
      OrderRepository orders,
      PaymentGateway payments,
      OrderAuditPort audit,
      Clock clock) {
    this.baskets = baskets;
    this.orders = orders;
    this.payments = payments;
    this.audit = audit;
    this.clock = clock;
  }

  public Order checkout(UUID id, CardDetails card, String discountCode) {
    return baskets.withLock(
        id,
        () -> {
          Basket basket =
              baskets
                  .findById(id)
                  .orElseThrow(
                      () -> new BusinessException(ErrorCode.BASKET_NOT_FOUND, "Basket not found."));
          basket.requireCheckoutReady();
          // A checkout override is local until payment succeeds: failures leave the basket
          // unchanged.
          Basket priced =
              discountCode == null
                  ? basket
                  : basket.applyPromotion(Promotion.fromCode(discountCode));
          payments.authorize(card, priced.totalPrice());
          Order order = Order.from(priced, clock.instant());
          orders.save(order);
          baskets.save(priced.checkedOut());
          audit.successfulCheckout(order);
          return order;
        });
  }
}
