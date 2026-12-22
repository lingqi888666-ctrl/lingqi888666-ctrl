package com.example.ecommerce.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class Requests {
  private Requests() {}

  public record CreateBasket(@NotNull @Positive Long customerId) {}

  public record AddItem(
      @NotBlank @Size(max = 32) String productCode, @NotNull @Positive Integer quantity) {}

  public record ApplyPromotion(@NotBlank @Size(max = 32) String discountCode) {}

  public record Payment(
      @NotBlank @Pattern(regexp = "[0-9]{13,19}", message = "must contain 13 to 19 digits")
          String cardNumber,
      @NotBlank
          @Pattern(
              regexp = "(0[1-9]|1[0-2])/[0-9]{2}",
              message = "must use MM/yy with a valid month")
          String expiry) {
    @Override
    public String toString() {
      return "Payment[REDACTED]";
    }
  }

  public record CreateOrder(
      @NotNull UUID basketId,
      @NotNull @Valid Payment payment,
      @Size(min = 1, max = 32) String discountCode) {
    @Override
    public String toString() {
      return "CreateOrder[basketId=" + basketId + ", payment=REDACTED]";
    }
  }
}
