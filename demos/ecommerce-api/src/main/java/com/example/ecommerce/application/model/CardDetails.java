package com.example.ecommerce.application.model;

/** Transient input only: never persist or log this object. */
public record CardDetails(String cardNumber, String expiry) {
  @Override
  public String toString() {
    return "CardDetails[REDACTED]";
  }
}
