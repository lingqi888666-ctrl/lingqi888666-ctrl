package com.example.ecommerce.domain.model;

import java.util.Objects;

public record Product(String productCode, String name, Money fullPrice) {
  public Product {
    Objects.requireNonNull(productCode);
    Objects.requireNonNull(name);
    Objects.requireNonNull(fullPrice);
  }
}
