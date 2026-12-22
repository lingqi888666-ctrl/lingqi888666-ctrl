package com.example.ecommerce.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.application.port.out.BasketRepository;
import com.example.ecommerce.application.port.out.OrderAuditPort;
import com.example.ecommerce.application.port.out.OrderRepository;
import com.example.ecommerce.application.port.out.PaymentGateway;
import com.example.ecommerce.application.usecase.CheckoutService;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.BasketStatus;
import com.example.ecommerce.domain.model.Customer;
import com.example.ecommerce.domain.model.Money;
import com.example.ecommerce.domain.model.Order;
import com.example.ecommerce.domain.model.Product;
import com.example.ecommerce.domain.model.Promotion;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pure application tests: no Spring context and no infrastructure imports. */
@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {
  @Mock BasketRepository baskets;
  @Mock OrderRepository orders;
  @Mock PaymentGateway payments;
  @Mock OrderAuditPort audit;
  private CheckoutService checkout;
  private Basket basket;
  private final CardDetails card = new CardDetails("4000056655665556", "01/27");

  @BeforeEach
  void setup() {
    checkout =
        new CheckoutService(
            baskets,
            orders,
            payments,
            audit,
            Clock.fixed(Instant.parse("2026-11-20T00:00:00Z"), ZoneOffset.UTC));
    basket =
        Basket.empty(new Customer(1234))
            .addItem(new Product("P1001", "Keyboard", Money.of("50")), 2);
    when(baskets.withLock(any(), any())).thenAnswer(i -> i.<Supplier<Order>>getArgument(1).get());
  }

  private void found() {
    when(baskets.findById(basket.basketId())).thenReturn(Optional.of(basket));
  }

  @Test
  void successfulPaymentSavesOneSnapshotAndLogsConversion() {
    found();
    Order order = checkout.checkout(basket.basketId(), card, null);
    assertThat(order.totalPrice()).isEqualTo(Money.of("100"));
    assertThat(order.createdAt()).isEqualTo(Instant.parse("2026-11-20T00:00:00Z"));
    var sequence = inOrder(payments, orders, baskets, audit);
    sequence.verify(payments).authorize(card, Money.of("100"));
    sequence.verify(orders).save(order);
    sequence.verify(baskets).save(argThat(b -> b.status() == BasketStatus.CHECKED_OUT));
    sequence.verify(audit).successfulCheckout(order);
  }

  @Test
  void checkoutCodeOverridesBasketPromotion() {
    basket = basket.applyPromotion(Promotion.DISCOUNT10);
    found();
    assertThat(checkout.checkout(basket.basketId(), card, "DISCOUNT20").totalPrice())
        .isEqualTo(Money.of("80"));
    verify(payments).authorize(card, Money.of("80"));
  }

  @Test
  void omittedCodeUsesStoredPromotion() {
    basket = basket.applyPromotion(Promotion.DISCOUNT10);
    found();
    assertThat(checkout.checkout(basket.basketId(), card, null).totalPrice())
        .isEqualTo(Money.of("90"));
  }

  @Test
  void rejectedPaymentNeverSavesOrChangesBasket() {
    found();
    doThrow(new BusinessException(ErrorCode.INVALID_CARD_NUMBER, "Invalid card."))
        .when(payments)
        .authorize(any(), any());
    assertThatThrownBy(() -> checkout.checkout(basket.basketId(), card, "DISCOUNT20"))
        .isInstanceOf(BusinessException.class);
    verifyNoInteractions(orders, audit);
    verify(baskets, never()).save(any());
    assertThat(basket.promotion()).isNull();
    assertThat(basket.status()).isEqualTo(BasketStatus.ACTIVE);
  }

  @Test
  void invalidCodeNeverCallsPayment() {
    found();
    assertThatThrownBy(() -> checkout.checkout(basket.basketId(), card, "BOGUS"))
        .isInstanceOf(BusinessException.class);
    verifyNoInteractions(payments, orders, audit);
  }

  @Test
  void missingBasketNeverCallsPayment() {
    when(baskets.findById(basket.basketId())).thenReturn(Optional.empty());
    assertThatThrownBy(() -> checkout.checkout(basket.basketId(), card, null))
        .isInstanceOf(BusinessException.class);
    verifyNoInteractions(payments, orders, audit);
  }

  @Test
  void emptyBasketNeverCallsPayment() {
    basket = Basket.empty(new Customer(1234));
    found();
    assertThatThrownBy(() -> checkout.checkout(basket.basketId(), card, null))
        .isInstanceOf(BusinessException.class);
    verifyNoInteractions(payments, orders, audit);
  }

  @Test
  void duplicateCheckoutNeverCallsPayment() {
    basket = basket.checkedOut();
    found();
    assertThatThrownBy(() -> checkout.checkout(basket.basketId(), card, null))
        .isInstanceOf(BusinessException.class);
    verifyNoInteractions(payments, orders, audit);
  }
}
