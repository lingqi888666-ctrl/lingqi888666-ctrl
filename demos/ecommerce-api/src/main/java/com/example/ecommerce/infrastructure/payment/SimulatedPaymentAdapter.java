package com.example.ecommerce.infrastructure.payment;

import com.example.ecommerce.application.model.CardDetails;
import com.example.ecommerce.application.port.out.PaymentGateway;
import com.example.ecommerce.domain.exception.BusinessException;
import com.example.ecommerce.domain.exception.ErrorCode;
import com.example.ecommerce.domain.model.Money;
import java.time.Clock;
import java.time.YearMonth;

public final class SimulatedPaymentAdapter implements PaymentGateway {
  private final Clock clock;
  private final SimulatedCardProcessor processor;

  public SimulatedPaymentAdapter(Clock clock, SimulatedCardProcessor processor) {
    this.clock = clock;
    this.processor = processor;
  }

  public void authorize(CardDetails card, Money amount) {
    if (card == null || card.cardNumber() == null || !card.cardNumber().matches("[0-9]{13,19}"))
      throw new BusinessException(
          ErrorCode.VALIDATION_ERROR, "Card number must contain 13 to 19 digits.");
    if (card.expiry() == null || !card.expiry().matches("(0[1-9]|1[0-2])/[0-9]{2}"))
      throw new BusinessException(
          ErrorCode.INVALID_EXPIRY_FORMAT, "Expiry must use MM/yy with a valid month.");
    if (!LuhnValidator.isValid(card.cardNumber()))
      throw new BusinessException(
          ErrorCode.INVALID_CARD_NUMBER, "The credit card number failed Luhn validation.");
    YearMonth expiry =
        YearMonth.of(
            2000 + Integer.parseInt(card.expiry().substring(3)),
            Integer.parseInt(card.expiry().substring(0, 2)));
    if (expiry.isBefore(YearMonth.now(clock)))
      throw new BusinessException(ErrorCode.EXPIRED_CARD, "The credit card has expired.");
    if (!processor.charge(
        card.cardNumber(),
        expiry.getYear(),
        expiry.getMonthValue(),
        amount.amount().movePointRight(2)))
      throw new BusinessException(ErrorCode.INVALID_CARD_NUMBER, "Simulated payment was rejected.");
  }
}
