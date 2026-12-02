package dev.billing.ledger;

import static org.assertj.core.api.Assertions.assertThat;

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

    private static LedgerEntry entry(UUID accountId, EntryType type, String amount) {
        return new LedgerEntry(
                UUID.randomUUID(),
                accountId,
                Instant.now(),
                LocalDate.of(2026, 3, 1),
                new Money(new BigDecimal(amount), EUR),
                type,
                null);
    }
}