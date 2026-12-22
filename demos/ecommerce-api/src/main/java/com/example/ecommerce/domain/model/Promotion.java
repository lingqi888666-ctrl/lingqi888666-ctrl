package com.example.ecommerce.domain.model;

import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import java.math.BigDecimal;

public enum Promotion {
  DISCOUNT10("0.10"),
  DISCOUNT20("0.20");
  private final BigDecimal discountRate;

  Promotion(String rate) {
    this.discountRate = new BigDecimal(rate);
  }

  public BigDecimal discountRate() {
    return discountRate;
  }

  public static Promotion fromCode(String code) {
    for (Promotion p : values()) if (p.name().equals(code)) return p;
    throw new BusinessException(ErrorCode.INVALID_PROMOTION_CODE, "Use DISCOUNT10 or DISCOUNT20.");
  }
}
