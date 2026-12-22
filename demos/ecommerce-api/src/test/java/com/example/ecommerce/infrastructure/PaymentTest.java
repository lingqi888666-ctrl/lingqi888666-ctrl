package com.example.ecommerce.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Money;
import com.example.ecommerce.infrastructure.payment.LuhnValidator;
import com.example.ecommerce.infrastructure.payment.SimulatedCardProcessor;
import com.example.ecommerce.infrastructure.payment.SimulatedPaymentAdapter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PaymentTest {
  @Test
  void sensitiveInputsHaveRedactedToString() {
    var card = new CardDetails("4000056655665556", "01/27");
    assertThat(card.toString()).doesNotContain(card.cardNumber(), card.expiry());
  }

  private final SimulatedPaymentAdapter gateway =
      new SimulatedPaymentAdapter(
          Clock.fixed(Instant.parse("2026-11-20T00:00:00Z"), ZoneOffset.UTC),
          new SimulatedCardProcessor());

  @ParameterizedTest
  @ValueSource(strings = {"4000056655665556", "4111111111111111", "5555555555554444"})
  void validLuhn(String number) {
    assertThat(LuhnValidator.isValid(number)).isTrue();
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(
      strings = {
        "",
        "4000056655665557",
        "123",
        "0000000000000000",
        "4111 1111 1111 1111",
        "411111111111111x"
      })
  void invalidLuhn(String number) {
    assertThat(LuhnValidator.isValid(number)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {"01/27", "11/26", "12/99"})
  void validExpiryIncludingCurrentMonth(String expiry) {
    assertThatCode(
            () -> gateway.authorize(new CardDetails("4000056655665556", expiry), Money.of("50")))
        .doesNotThrowAnyException();
  }

  @ParameterizedTest
  @CsvSource({
    "10/26,EXPIRED_CARD",
    "12/25,EXPIRED_CARD",
    "13/27,INVALID_EXPIRY_FORMAT",
    "00/27,INVALID_EXPIRY_FORMAT",
    "1/27,INVALID_EXPIRY_FORMAT",
    "abc,INVALID_EXPIRY_FORMAT"
  })
  void invalidExpiry(String expiry, ErrorCode code) {
    assertThatThrownBy(
            () -> gateway.authorize(new CardDetails("4000056655665556", expiry), Money.of("50")))
        .isInstanceOf(BusinessException.class)
        .extracting("code")
        .isEqualTo(code);
  }

  @Test
  void invalidCardRejectedBeforeProcessing() {
    assertThatThrownBy(
            () -> gateway.authorize(new CardDetails("4000056655665557", "01/27"), Money.of("50")))
        .isInstanceOf(BusinessException.class)
        .extracting("code")
        .isEqualTo(ErrorCode.INVALID_CARD_NUMBER);
  }

  @Test
  void monthBoundaryUsesInjectedClock() {
    var nextMonth =
        new SimulatedPaymentAdapter(
            Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC),
            new SimulatedCardProcessor());
    assertThatThrownBy(
            () -> nextMonth.authorize(new CardDetails("4000056655665556", "11/26"), Money.of("50")))
        .isInstanceOf(BusinessException.class);
  }
}
