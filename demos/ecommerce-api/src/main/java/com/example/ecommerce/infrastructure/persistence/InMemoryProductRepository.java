package com.example.ecommerce.infrastructure.persistence;

import com.example.ecommerce.application.port.out.ProductRepository;
import com.example.ecommerce.domain.model.Money;
import com.example.ecommerce.domain.model.Product;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryProductRepository implements ProductRepository {
  private final Map<String, Product> products;

  public InMemoryProductRepository() {
    var data = new LinkedHashMap<String, Product>();
    add(data, "P1001", "Keyboard", "50.00");
    add(data, "P1002", "Mouse", "80.00");
    add(data, "P1003", "USB Cable", "15.50");
    add(data, "P1004", "Headphones", "120.00");
    add(data, "P1005", "Monitor Stand", "45.00");
    products = Collections.unmodifiableMap(data);
  }

  private static void add(Map<String, Product> map, String code, String name, String price) {
    map.put(code, new Product(code, name, Money.of(price)));
  }

  public List<Product> findAll() {
    return List.copyOf(products.values());
  }

  public Optional<Product> findByCode(String code) {
    return Optional.ofNullable(products.get(code));
  }
}
