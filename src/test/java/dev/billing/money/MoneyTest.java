package dev.billing.money;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void addsAmountsInTheSameCurrency() {
        Money hundred = new Money(new BigDecimal("100.00"), EUR);
        Money fifty = new Money(new BigDecimal("50.00"), EUR);

        Money sum = hundred.add(fifty);

        assertThat(sum).isEqualTo(new Money(new BigDecimal("150.00"), EUR));
    }
}