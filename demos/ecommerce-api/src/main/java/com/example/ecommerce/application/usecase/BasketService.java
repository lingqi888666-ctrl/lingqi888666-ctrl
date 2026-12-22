package com.example.ecommerce.application.usecase;

import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.application.port.out.ProductRepository;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.Customer;
import com.example.ecommerce.domain.model.Product;
import com.example.ecommerce.domain.model.Promotion;
import java.util.UUID;
import java.util.function.Function;

public final class BasketService {
  private final BasketRepository baskets;
  private final ProductRepository products;
  private final OrderAuditPort audit;

  public BasketService(BasketRepository baskets, ProductRepository products, OrderAuditPort audit) {
    this.baskets = baskets;
    this.products = products;
    this.audit = audit;
  }

  public Basket create(long customerId) {
    if (customerId != 1234)
      throw new BusinessException(
          ErrorCode.CUSTOMER_NOT_FOUND, "Customer is not registered in this demo.");
    Basket basket = baskets.save(Basket.empty(new Customer(customerId)));
    audit.basketEvent("BASKET_CREATED", basket);
    return basket;
  }

  public Basket find(UUID id) {
    return baskets
        .findById(id)
        .orElseThrow(() -> new BusinessException(ErrorCode.BASKET_NOT_FOUND, "Basket not found."));
  }

  public Basket addItem(UUID id, String code, int quantity) {
    return update(
        id,
        "BASKET_ITEM_ADDED",
        basket -> {
          Product product =
              products
                  .findByCode(code)
                  .orElseThrow(
                      () ->
                          new BusinessException(ErrorCode.PRODUCT_NOT_FOUND, "Product not found."));
          return basket.addItem(product, quantity);
        });
  }

  public Basket applyPromotion(UUID id, String code) {
    return update(
        id, "PROMOTION_APPLIED", basket -> basket.applyPromotion(Promotion.fromCode(code)));
  }

  private Basket update(UUID id, String event, Function<Basket, Basket> change) {
    return baskets.withLock(
        id,
        () -> {
          Basket current = find(id);
          current.requireActive();
          Basket updated = baskets.save(change.apply(current));
          audit.basketEvent(event, updated);
          return updated;
        });
  }
}
