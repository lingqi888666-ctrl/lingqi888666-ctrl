package com.example.ecommerce.application.port.out;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.domain.model.Money;

public interface PaymentGateway {
  void authorize(CardDetails card, Money amount);
}
