package dev.billing.ledger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.billing.money.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LedgerTest {

    private static final Currency EUR = Currency.getInstance("EUR");
    private static final UUID ACCOUNT = UUID.randomUUID();
    private static final UUID OTHER_ACCOUNT = UUID.randomUUID();

    @Test
    void balanceIsTheSumOfTheAccountsEntries() {
        Ledger ledger = new Ledger(List.of(
                entry(ACCOUNT, EntryType.BILL, "100.00"),
                entry(ACCOUNT, EntryType.PAYMENT, "-50.00"),
                entry(OTHER_ACCOUNT, EntryType.BILL, "999.00"),
                entry(ACCOUNT, EntryType.BILL, "100.00"),
                entry(ACCOUNT, EntryType.PAYMENT, "-80.00")));

        Money balance = ledger.balanceOf(ACCOUNT);

        assertThat(balance).isEqualTo(new Money(new BigDecimal("70.00"), EUR));
    }

    @Test
    void balanceAsOfADateCountsOnlyEntriesUpToThatDate() {
        Ledger ledger = new Ledger(List.of(
                entry(ACCOUNT, EntryType.BILL, "100", LocalDate.of(2026, 3, 1)),
                entry(ACCOUNT, EntryType.PAYMENT, "-50", LocalDate.of(2026, 3, 10)),
                entry(ACCOUNT, EntryType.BILL, "100", LocalDate.of(2026, 3, 20)),
                entry(ACCOUNT, EntryType.PAYMENT, "-80", LocalDate.of(2026, 4, 1))));

        Money balance = ledger.balanceOf(ACCOUNT, LocalDate.of(2026, 3, 15));

        assertThat(balance).isEqualTo(new Money(new BigDecimal("50.00"), EUR));
    }

    @Test
    void balanceAsOfADateIncludesEntriesOnThatDate() {
        Ledger ledger = new Ledger(List.of(
                entry(ACCOUNT, EntryType.BILL, "100", LocalDate.of(2026, 3, 15))));

        Money balance = ledger.balanceOf(ACCOUNT, LocalDate.of(2026, 3, 15));

        assertThat(balance).isEqualTo(new Money(new BigDecimal("100.00"), EUR));
    }

    @Test
    void postedEntryCountsInTheBalance() {
        Ledger ledger = new Ledger(List.of());

        ledger.post(entry(ACCOUNT, EntryType.BILL, "100"));

        assertThat(ledger.balanceOf(ACCOUNT)).isEqualTo(new Money(new BigDecimal("100.00"), EUR));
    }

    @Test
    void reversingAnEntryCancelsItInTheBalance() {
        LedgerEntry bill = entry(ACCOUNT, EntryType.BILL, "100");
        Ledger ledger = new Ledger(List.of());
        ledger.post(bill);

        ledger.reverse(bill.id());

        assertThat(ledger.balanceOf(ACCOUNT)).isEqualTo(new Money(new BigDecimal("0.00"), EUR));
    }

    @Test
    void anEntryCannotBeReversedTwice() {
        LedgerEntry bill = entry(ACCOUNT, EntryType.BILL, "100");
        Ledger ledger = new Ledger(List.of());
        ledger.post(bill);
        ledger.reverse(bill.id());

        assertThatThrownBy(() -> ledger.reverse(bill.id()))
                .isInstanceOf(IllegalStateException.class);
    }

    private static LedgerEntry entry(UUID accountId, EntryType type, String amount) {
        return entry(accountId, type, amount, LocalDate.of(2026, 3, 1));
    }

    private static LedgerEntry entry(UUID accountId, EntryType type, String amount, LocalDate valueDate) {
        return new LedgerEntry(
                UUID.randomUUID(),
                accountId,
                Instant.now(),
                valueDate,
                new Money(new BigDecimal(amount), EUR),
                type,
                null);
    }
}