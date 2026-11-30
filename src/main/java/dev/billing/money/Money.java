package dev.billing.money;

import java.math.BigDecimal;
import java.util.Currency;

public record Money(BigDecimal amount, Currency currency) {

    public Money add(Money other) {
        return new Money(amount.add(other.amount()), currency);
    }
}
