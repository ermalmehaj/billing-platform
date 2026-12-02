package dev.billing.ledger;

import java.util.UUID;
import java.time.Instant;
import java.time.LocalDate;
import dev.billing.money.Money;

public record LedgerEntry(UUID id,
                          UUID accountId,
                          Instant recordedAt,
                          LocalDate valueDate,
                          Money amount,
                          EntryType type,
                          UUID reverses) {
}
