package com.example.ecommerce.presentation.controller;

import com.example.ecommerce.application.usecase.BasketService;
import com.example.ecommerce.presentation.dto.Requests.AddItem;
import com.example.ecommerce.presentation.dto.Requests.ApplyPromotion;
import com.example.ecommerce.presentation.dto.Requests.CreateBasket;
import com.example.ecommerce.presentation.dto.Responses.BasketResponse;
import com.example.ecommerce.presentation.mapper.ResponseMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/baskets")
public class BasketController {
  private final BasketService baskets;

  public BasketController(BasketService baskets) {
    this.baskets = baskets;
  }

  @PostMapping
  public ResponseEntity<BasketResponse> create(@Valid @RequestBody CreateBasket request) {
    BasketResponse response = ResponseMapper.basket(baskets.create(request.customerId()));
    return ResponseEntity.created(URI.create("/api/v1/baskets/" + response.basketId()))
        .body(response);
  }

  @GetMapping("/{id}")
  public BasketResponse find(@PathVariable UUID id) {
    return ResponseMapper.basket(baskets.find(id));
  }

  @PostMapping("/{id}/items")
  public BasketResponse add(@PathVariable UUID id, @Valid @RequestBody AddItem request) {
    return ResponseMapper.basket(baskets.addItem(id, request.productCode(), request.quantity()));
  }

  @PutMapping("/{id}/promotion")
  public BasketResponse promotion(
      @PathVariable UUID id, @Valid @RequestBody ApplyPromotion request) {
    return ResponseMapper.basket(baskets.applyPromotion(id, request.discountCode()));
  }
}
