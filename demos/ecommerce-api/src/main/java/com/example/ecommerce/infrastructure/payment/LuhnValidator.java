package com.example.ecommerce.infrastructure.payment;

public final class LuhnValidator {
  private LuhnValidator() {}

  public static boolean isValid(String number) {
    if (number == null || !number.matches("[0-9]{13,19}") || number.chars().allMatch(c -> c == '0'))
      return false;
    int sum = 0;
    boolean doubleDigit = false;
    for (int i = number.length() - 1; i >= 0; i--) {
      int digit = number.charAt(i) - '0';
      if (doubleDigit) {
        digit *= 2;
        if (digit > 9) digit -= 9;
      }
      sum += digit;
      doubleDigit = !doubleDigit;
    }
    return sum % 10 == 0;
  }
}
