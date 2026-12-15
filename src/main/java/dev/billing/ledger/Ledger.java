package dev.billing.ledger;

import dev.billing.money.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

public class Ledger {

    private static final Currency EUR = Currency.getInstance("EUR");

    private final List<LedgerEntry> entries;

    public Ledger(List<LedgerEntry> entries) {
        this.entries = new ArrayList<>(entries);
    }

    public void post(LedgerEntry entry) {
        entries.add(entry);
    }

    public LedgerEntry reverse(UUID entryId) {
        LedgerEntry original = entries.stream()
                .filter(entry -> entry.id().equals(entryId))
                .findFirst()
                .orElseThrow(() -> new EntryNotFoundException("No entry with id " + entryId));

        boolean alreadyReversed = entries.stream()
                .anyMatch(entry -> entryId.equals(entry.reverses()));
        if (alreadyReversed) {
            throw new EntryAlreadyReversedException("Entry " + entryId + " is already reversed");
        }

        LedgerEntry reversal = new LedgerEntry(
                UUID.randomUUID(),
                original.accountId(),
                Instant.now(),
                original.valueDate(),   // a storno counts from the original's value date
                original.amount().negate(),
                original.type(),
                original.id());
        post(reversal);
        return reversal;
    }

    public Money balanceOf(UUID accountId) {
        return entries.stream()
                .filter(entry -> entry.accountId().equals(accountId))
                .map(entry -> entry.amount())
                .reduce(new Money(BigDecimal.ZERO, EUR), (total, amount) -> total.add(amount));
    }

    public Money balanceOf(UUID accountId, LocalDate asOf) {
        return entries.stream()
                .filter(entry -> entry.accountId().equals(accountId))
                .filter(entry -> !entry.valueDate().isAfter(asOf))
                .map(entry -> entry.amount())
                .reduce(new Money(BigDecimal.ZERO, EUR), (total, amount) -> total.add(amount));
    }
}