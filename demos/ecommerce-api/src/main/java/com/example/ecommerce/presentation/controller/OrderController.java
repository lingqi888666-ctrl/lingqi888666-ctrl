package com.example.ecommerce.presentation.controller;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.application.usecase.CheckoutService;
import com.example.ecommerce.application.usecase.OrderQueryService;
import com.example.ecommerce.presentation.dto.Requests.CreateOrder;
import com.example.ecommerce.presentation.dto.Responses.OrderResponse;
import com.example.ecommerce.presentation.mapper.ResponseMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
  private final CheckoutService checkout;
  private final OrderQueryService orders;

  public OrderController(CheckoutService checkout, OrderQueryService orders) {
    this.checkout = checkout;
    this.orders = orders;
  }

  @PostMapping
  public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrder request) {
    OrderResponse response =
        ResponseMapper.order(
            checkout.checkout(
                request.basketId(),
                new CardDetails(request.payment().cardNumber(), request.payment().expiry()),
                request.discountCode()));
    return ResponseEntity.created(URI.create("/api/v1/orders/" + response.orderId()))
        .body(response);
  }

  @GetMapping
  public List<OrderResponse> findAll() {
    return orders.findAll().stream().map(ResponseMapper::order).toList();
  }

  @GetMapping("/{id}")
  public OrderResponse find(@PathVariable UUID id) {
    return ResponseMapper.order(orders.find(id));
  }
}
