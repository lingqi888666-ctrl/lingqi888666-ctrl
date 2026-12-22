package com.example.ecommerce.application.usecase;

import com.example.ecommerce.application.port.out.ProductRepository;
import com.example.ecommerce.domain.model.Product;
import java.util.List;

public final class ProductQueryService {
  private final ProductRepository products;

  public ProductQueryService(ProductRepository products) {
    this.products = products;
  }

  public List<Product> findAll() {
    return products.findAll();
  }
}
