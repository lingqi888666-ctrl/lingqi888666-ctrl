package com.example.ecommerce.infrastructure.config;

import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.application.port.out.PaymentGateway;
import com.example.ecommerce.application.port.out.ProductRepository;
import com.example.ecommerce.application.usecase.BasketService;
import com.example.ecommerce.application.usecase.CheckoutService;
import com.example.ecommerce.application.usecase.OrderQueryService;
import com.example.ecommerce.application.usecase.ProductQueryService;
import com.example.ecommerce.infrastructure.logging.Slf4jOrderAuditAdapter;
import com.example.ecommerce.infrastructure.payment.SimulatedCardProcessor;
import com.example.ecommerce.infrastructure.payment.SimulatedPaymentAdapter;
import com.example.ecommerce.infrastructure.persistence.InMemoryBasketRepository;
import com.example.ecommerce.infrastructure.persistence.InMemoryOrderRepository;
import com.example.ecommerce.infrastructure.persistence.InMemoryProductRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfiguration {
  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  public ProductRepository productRepository() {
    return new InMemoryProductRepository();
  }

  @Bean
  public BasketRepository basketRepository() {
    return new InMemoryBasketRepository();
  }

  @Bean
  public OrderRepository orderRepository() {
    return new InMemoryOrderRepository();
  }

  @Bean
  public OrderAuditPort auditPort() {
    return new Slf4jOrderAuditAdapter();
  }

  @Bean
  public PaymentGateway paymentGateway(Clock clock) {
    return new SimulatedPaymentAdapter(clock, new SimulatedCardProcessor());
  }

  @Bean
  public ProductQueryService productQueryService(ProductRepository p) {
    return new ProductQueryService(p);
  }

  @Bean
  public BasketService basketService(BasketRepository b, ProductRepository p, OrderAuditPort a) {
    return new BasketService(b, p, a);
  }

  @Bean
  public OrderQueryService orderQueryService(OrderRepository o) {
    return new OrderQueryService(o);
  }

  @Bean
  public CheckoutService checkoutService(
      BasketRepository b, OrderRepository o, PaymentGateway p, OrderAuditPort a, Clock c) {
    return new CheckoutService(b, o, p, a, c);
  }
}
