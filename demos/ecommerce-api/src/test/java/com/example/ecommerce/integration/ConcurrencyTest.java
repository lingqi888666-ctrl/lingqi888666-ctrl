package com.example.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.application.port.out.PaymentGateway;
import com.example.ecommerce.application.usecase.BasketService;
import com.example.ecommerce.application.usecase.CheckoutService;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.infrastructure.persistence.InMemoryBasketRepository;
import com.example.ecommerce.infrastructure.persistence.InMemoryOrderRepository;
import com.example.ecommerce.infrastructure.persistence.InMemoryProductRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ConcurrencyTest {
  @Test
  void concurrentCheckoutsAuthorizeAndSaveExactlyOnce() throws Exception {
    BasketRepository baskets = new InMemoryBasketRepository();
    OrderRepository orders = new InMemoryOrderRepository();
    var audit = mock(OrderAuditPort.class);
    var service = new BasketService(baskets, new InMemoryProductRepository(), audit);
    var id = service.create(1234).basketId();
    service.addItem(id, "P1001", 1);
    var calls = new AtomicInteger();
    PaymentGateway payments = (card, amount) -> calls.incrementAndGet();
    var checkout = new CheckoutService(baskets, orders, payments, audit, Clock.systemUTC());
    var start = new CountDownLatch(1);
    var pool = Executors.newFixedThreadPool(8);
    try {
      List<Future<Boolean>> futures = new ArrayList<>();
      for (int i = 0; i < 8; i++)
        futures.add(
            pool.submit(
                () -> {
                  start.await();
                  try {
                    checkout.checkout(id, new CardDetails("test", "test"), null);
                    return true;
                  } catch (BusinessException e) {
                    return false;
                  }
                }));
      start.countDown();
      int successes = 0;
      for (var f : futures) if (f.get(10, TimeUnit.SECONDS)) successes++;
      assertThat(successes).isEqualTo(1);
      assertThat(calls).hasValue(1);
      assertThat(orders.findAll()).hasSize(1);
    } finally {
      pool.shutdownNow();
    }
  }

  @Test
  void concurrentAdditionsCannotLoseUpdates() throws Exception {
    BasketRepository baskets = new InMemoryBasketRepository();
    var service =
        new BasketService(baskets, new InMemoryProductRepository(), mock(OrderAuditPort.class));
    var id = service.create(1234).basketId();
    var pool = Executors.newFixedThreadPool(8);
    try {
      List<Callable<Object>> tasks = new ArrayList<>();
      for (int i = 0; i < 100; i++) tasks.add(() -> service.addItem(id, "P1001", 1));
      for (var f : pool.invokeAll(tasks)) f.get();
      assertThat(service.find(id).items().get(0).quantity()).isEqualTo(100);
    } finally {
      pool.shutdownNow();
    }
  }
}
