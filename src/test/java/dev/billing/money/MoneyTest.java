package dev.billing.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void addsAmountsInTheSameCurrency() {
        Money hundred = new Money(new BigDecimal("100.00"), EUR);
        Money fifty = new Money(new BigDecimal("50.00"), EUR);

        Money sum = hundred.add(fifty);

        assertThat(sum).isEqualTo(new Money(new BigDecimal("150.00"), EUR));
    }

    @Test
    void refusesToAddDifferentCurrencies() {
        Money euros = new Money(new BigDecimal("100.00"), EUR);
        Money dollars = new Money(new BigDecimal("50.00"), USD);

        assertThatThrownBy(() -> euros.add(dollars))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void treatsTenAndTenPointZeroAsEqual() {
        Money oneZero = new Money(new BigDecimal("10.0"), EUR);
        Money twoZeros = new Money(new BigDecimal("10.00"), EUR);

        assertThat(oneZero).isEqualTo(twoZeros);
    }

    @Test
    void refusesMoreDecimalPlacesThanTheCurrencyAllows() {
        BigDecimal tooPrecise = new BigDecimal("10.005");

        assertThatThrownBy(() -> new Money(tooPrecise, EUR))
                .isInstanceOf(ArithmeticException.class);
    }

    @Test
    void negateFlipsTheSign() {
        Money money = new Money(new BigDecimal("100.00"), EUR);

        assertThat(money.negate()).isEqualTo(new Money(new BigDecimal("-100.00"), EUR));
    }
}