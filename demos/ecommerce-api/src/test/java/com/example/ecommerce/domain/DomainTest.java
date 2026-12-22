package com.example.ecommerce.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Basket;
import com.example.ecommerce.domain.model.BasketStatus;
import com.example.ecommerce.domain.model.Customer;
import com.example.ecommerce.domain.model.Money;
import com.example.ecommerce.domain.model.Order;
import com.example.ecommerce.domain.model.Product;
import com.example.ecommerce.domain.model.Promotion;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DomainTest {
  private final Product keyboard = new Product("P1001", "Keyboard", Money.of("50"));

  private Basket basket() {
    return Basket.empty(new Customer(1234));
  }

  @Test
  void newBasketIsEmptyAndActive() {
    Basket b = basket();
    assertThat(b.items()).isEmpty();
    assertThat(b.status()).isEqualTo(BasketStatus.ACTIVE);
    assertThat(b.totalPrice()).isEqualTo(Money.ZERO);
  }

  @Test
  void repeatedProductAccumulatesWithoutMutatingOriginal() {
    Basket b = basket().addItem(keyboard, 2);
    Basket next = b.addItem(keyboard, 1);
    assertThat(b.items().get(0).quantity()).isEqualTo(2);
    assertThat(next.items()).hasSize(1);
    assertThat(next.items().get(0).quantity()).isEqualTo(3);
  }

  @ParameterizedTest
  @CsvSource({"DISCOUNT10,162.00", "DISCOUNT20,144.00"})
  void discountsUseDecimalArithmetic(String code, String expected) {
    Basket b =
        basket()
            .addItem(keyboard, 2)
            .addItem(new Product("P1002", "Mouse", Money.of("80")), 1)
            .applyPromotion(Promotion.fromCode(code));
    assertThat(b.subtotal()).isEqualTo(Money.of("180"));
    assertThat(b.totalPrice()).isEqualTo(Money.of(expected));
    assertThat(b.discountAmount().plus(b.totalPrice())).isEqualTo(b.subtotal());
  }

  @Test
  void noDiscountChargesFullPrice() {
    assertThat(basket().addItem(keyboard, 1).totalPrice()).isEqualTo(Money.of("50"));
  }

  @Test
  void promotionReplacesRatherThanStacks() {
    Basket b =
        basket()
            .addItem(keyboard, 1)
            .applyPromotion(Promotion.DISCOUNT10)
            .applyPromotion(Promotion.DISCOUNT20);
    assertThat(b.totalPrice()).isEqualTo(Money.of("40"));
  }

  @Test
  void roundsDiscountOnceHalfUp() {
    Basket b =
        basket()
            .addItem(new Product("X", "X", Money.of("0.05")), 1)
            .applyPromotion(Promotion.DISCOUNT10);
    assertThat(b.discountAmount()).isEqualTo(Money.of("0.01"));
    assertThat(b.totalPrice()).isEqualTo(Money.of("0.04"));
  }

  @ParameterizedTest
  @CsvSource({"0", "-1"})
  void rejectsNonpositiveQuantity(int q) {
    assertThatThrownBy(() -> basket().addItem(keyboard, q)).isInstanceOf(BusinessException.class);
  }

  @Test
  void rejectsQuantityOverflow() {
    assertThatThrownBy(() -> basket().addItem(keyboard, Integer.MAX_VALUE).addItem(keyboard, 1))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void emptyBasketCannotCheckout() {
    assertThatThrownBy(() -> basket().checkedOut())
        .isInstanceOf(BusinessException.class)
        .extracting("code")
        .isEqualTo(ErrorCode.EMPTY_BASKET);
  }

  @Test
  void checkedOutBasketRejectsAllMutations() {
    Basket b = basket().addItem(keyboard, 1).checkedOut();
    assertThatThrownBy(() -> b.addItem(keyboard, 1)).isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> b.applyPromotion(Promotion.DISCOUNT10))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(b::checkedOut).isInstanceOf(BusinessException.class);
  }

  @Test
  void orderIsAnImmutableIndependentSnapshot() {
    Basket b = basket().addItem(keyboard, 1);
    Order o = Order.from(b, Instant.EPOCH);
    Basket changed = b.addItem(keyboard, 2).applyPromotion(Promotion.DISCOUNT20);
    assertThat(o.items().get(0).quantity()).isEqualTo(1);
    assertThat(o.totalPrice()).isEqualTo(Money.of("50"));
    assertThat(changed.totalPrice()).isEqualTo(Money.of("120"));
    assertThatThrownBy(() -> o.items().clear()).isInstanceOf(UnsupportedOperationException.class);
    assertThatThrownBy(() -> b.items().clear()).isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void invalidPromotionIsRejected() {
    assertThatThrownBy(() -> Promotion.fromCode("INVALID30")).isInstanceOf(BusinessException.class);
  }

  @Test
  void moneyRejectsNegativeAndNormalizesScale() {
    assertThat(Money.of("1")).isEqualTo(Money.of("1.00"));
    assertThatThrownBy(() -> Money.of("-1")).isInstanceOf(IllegalArgumentException.class);
  }
}
