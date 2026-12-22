package com.example.ecommerce.domain.model;

public record Customer(long customerId) {
  public Customer {
    if (customerId <= 0) throw new IllegalArgumentException("Invalid customer ID.");
  }
}
