package com.example.ecommerce.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.application.port.out.ProductRepository;
import com.example.ecommerce.application.usecase.BasketService;
import com.example.ecommerce.application.usecase.OrderQueryService;
import com.example.ecommerce.application.usecase.ProductQueryService;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.Customer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class BasketServiceTest {
  private final BasketRepository baskets = mock(BasketRepository.class);
  private final ProductRepository products = mock(ProductRepository.class);
  private final OrderAuditPort audit = mock(OrderAuditPort.class);
  private final BasketService service = new BasketService(baskets, products, audit);

  @Test
  void createsRegisteredCustomerBasketThroughRepository() {
    when(baskets.save(any())).thenAnswer(i -> i.getArgument(0));
    Basket b = service.create(1234);
    assertThat(b.customer().customerId()).isEqualTo(1234);
    verify(baskets).save(b);
    verify(audit).basketEvent("BASKET_CREATED", b);
  }

  @Test
  void rejectsUnknownCustomerBeforeSaving() {
    assertThatThrownBy(() -> service.create(7)).isInstanceOf(BusinessException.class);
    verifyNoInteractions(baskets, products, audit);
  }

  @Test
  void rejectsMissingBasket() {
    assertThatThrownBy(() -> service.find(UUID.randomUUID())).isInstanceOf(BusinessException.class);
  }

  @Test
  void unknownProductDoesNotSave() {
    Basket b = Basket.empty(new Customer(1234));
    when(baskets.withLock(any(), any())).thenAnswer(i -> i.<Supplier<Basket>>getArgument(1).get());
    when(baskets.findById(b.basketId())).thenReturn(Optional.of(b));
    assertThatThrownBy(() -> service.addItem(b.basketId(), "MISSING", 1))
        .isInstanceOf(BusinessException.class);
    verify(baskets, never()).save(any());
    verifyNoInteractions(audit);
  }

  @Test
  void productQueryDelegatesToPort() {
    when(products.findAll()).thenReturn(List.of());
    assertThat(new ProductQueryService(products).findAll()).isEmpty();
    verify(products).findAll();
  }

  @Test
  void missingOrderIsExplicit() {
    assertThatThrownBy(
            () -> new OrderQueryService(mock(OrderRepository.class)).find(UUID.randomUUID()))
        .isInstanceOf(BusinessException.class);
  }
}
