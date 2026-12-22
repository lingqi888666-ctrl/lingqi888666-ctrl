package com.example.ecommerce.presentation.controller;

import com.example.ecommerce.application.usecase.ProductQueryService;
import com.example.ecommerce.presentation.dto.Responses.ProductResponse;
import com.example.ecommerce.presentation.mapper.ResponseMapper;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
  private final ProductQueryService products;

  public ProductController(ProductQueryService products) {
    this.products = products;
  }

  @GetMapping
  public List<ProductResponse> findAll() {
    return products.findAll().stream().map(ResponseMapper::product).toList();
  }
}
