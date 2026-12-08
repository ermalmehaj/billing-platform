package dev.billing.ledger;

import dev.billing.money.Money;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries")
public class LedgerEntryEntity {

    @Id
    private UUID id;
    private UUID accountId;
    private Instant recordedAt;
    private LocalDate valueDate;
    private BigDecimal amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private EntryType type;
    private UUID reverses;

    protected LedgerEntryEntity() {
        // for JPA only
    }

    public static LedgerEntryEntity from(LedgerEntry entry) {
        LedgerEntryEntity entity = new LedgerEntryEntity();
        entity.id = entry.id();
        entity.accountId = entry.accountId();
        entity.recordedAt = entry.recordedAt();
        entity.valueDate = entry.valueDate();
        entity.amount = entry.amount().amount();
        entity.currency = entry.amount().currency().getCurrencyCode();
        entity.type = entry.type();
        entity.reverses = entry.reverses();
        return entity;
    }

    public LedgerEntry toDomain() {
        Money money = new Money(amount, Currency.getInstance(currency));
        return new LedgerEntry(id, accountId, recordedAt, valueDate, money, type, reverses);
    }
}