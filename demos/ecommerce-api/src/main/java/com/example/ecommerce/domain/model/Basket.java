package com.example.ecommerce.domain.model;

import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Immutable aggregate. Repository locking serializes all modifications of one basket. */
public record Basket(
    UUID basketId,
    Customer customer,
    List<BasketItem> items,
    Promotion promotion,
    BasketStatus status) {
  public Basket {
    Objects.requireNonNull(basketId);
    Objects.requireNonNull(customer);
    Objects.requireNonNull(status);
    items = List.copyOf(items);
  }

  public static Basket empty(Customer customer) {
    return new Basket(UUID.randomUUID(), customer, List.of(), null, BasketStatus.ACTIVE);
  }

  public void requireActive() {
    if (status != BasketStatus.ACTIVE)
      throw new BusinessException(
          ErrorCode.BASKET_ALREADY_CHECKED_OUT, "Basket has already been checked out.");
  }

  public void requireCheckoutReady() {
    requireActive();
    if (items.isEmpty())
      throw new BusinessException(ErrorCode.EMPTY_BASKET, "Cannot check out an empty basket.");
  }

  public Basket addItem(Product product, int quantity) {
    requireActive();
    var next = new ArrayList<>(items);
    for (int i = 0; i < next.size(); i++) {
      if (next.get(i).product().productCode().equals(product.productCode())) {
        next.set(i, next.get(i).add(quantity));
        return new Basket(basketId, customer, next, promotion, status);
      }
    }
    next.add(new BasketItem(product, quantity));
    return new Basket(basketId, customer, next, promotion, status);
  }

  public Basket applyPromotion(Promotion next) {
    requireActive();
    return new Basket(basketId, customer, items, Objects.requireNonNull(next), status);
  }

  public Money subtotal() {
    return items.stream().map(BasketItem::lineTotal).reduce(Money.ZERO, Money::plus);
  }

  public Money discountAmount() {
    return promotion == null ? Money.ZERO : subtotal().fraction(promotion.discountRate());
  }

  public Money totalPrice() {
    return subtotal().minus(discountAmount());
  }

  public Basket checkedOut() {
    requireCheckoutReady();
    return new Basket(basketId, customer, items, promotion, BasketStatus.CHECKED_OUT);
  }
}
