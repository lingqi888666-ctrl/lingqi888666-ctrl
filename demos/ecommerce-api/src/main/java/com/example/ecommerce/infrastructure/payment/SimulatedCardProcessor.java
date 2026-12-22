package com.example.ecommerce.infrastructure.payment;

import java.math.BigDecimal;

/** Deliberately different provider API: adapter translates Money to decimal minor units. */
public final class SimulatedCardProcessor {
  public boolean charge(String number, int expiryYear, int expiryMonth, BigDecimal minorUnits) {
    // Teaching simulator: validation occurs at the adapter boundary; no network or real charge.
    return minorUnits.signum() > 0;
  }
}
