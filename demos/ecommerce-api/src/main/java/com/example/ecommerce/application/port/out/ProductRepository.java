package com.example.ecommerce.application.port.out;

import com.example.ecommerce.domain.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
  List<Product> findAll();

  Optional<Product> findByCode(String productCode);
}
