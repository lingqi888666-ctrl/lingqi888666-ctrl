package com.example.ecommerce.domain.model;

import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import java.util.Objects;

public record BasketItem(Product product, int quantity) {
  public BasketItem {
    Objects.requireNonNull(product);
    if (quantity <= 0)
      throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Quantity must be positive.");
  }

  public Money lineTotal() {
    return product.fullPrice().times(quantity);
  }

  public BasketItem add(int extra) {
    if (extra <= 0 || quantity > Integer.MAX_VALUE - extra)
      throw new BusinessException(
          ErrorCode.VALIDATION_ERROR, "Quantity exceeds the supported range.");
    return new BasketItem(product, quantity + extra);
  }
}
