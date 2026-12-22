package com.example.ecommerce.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** A currency-neutral teaching value object; all amounts use two decimal places. */
public record Money(BigDecimal amount) {
  public static final Money ZERO = of("0.00");

  public Money {
    Objects.requireNonNull(amount);
    if (amount.signum() < 0) throw new IllegalArgumentException("Money cannot be negative.");
    amount = amount.setScale(2, RoundingMode.HALF_UP);
  }

  public static Money of(String value) {
    return new Money(new BigDecimal(value));
  }

  public Money plus(Money other) {
    return new Money(amount.add(other.amount));
  }

  public Money minus(Money other) {
    return new Money(amount.subtract(other.amount));
  }

  public Money times(int quantity) {
    return new Money(amount.multiply(BigDecimal.valueOf(quantity)));
  }

  public Money fraction(BigDecimal rate) {
    return new Money(amount.multiply(rate));
  }
}
