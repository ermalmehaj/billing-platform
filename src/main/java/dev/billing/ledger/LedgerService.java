package dev.billing.ledger;

import dev.billing.money.Money;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerService {

    private final LedgerEntryRepository repository;

    public LedgerService(LedgerEntryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Money balanceOf(UUID accountId) {
        return loadLedger(accountId).balanceOf(accountId);
    }

    @Transactional
    public LedgerEntry post(UUID accountId, LocalDate valueDate, Money amount, EntryType type) {
        LedgerEntry entry = new LedgerEntry(
                UUID.randomUUID(), accountId, Instant.now(), valueDate, amount, type, null);
        repository.save(LedgerEntryEntity.from(entry));
        return entry;
    }

    @Transactional
    public LedgerEntry reverse(UUID accountId, UUID entryId) {
        LedgerEntry reversal = loadLedger(accountId).reverse(entryId);
        repository.save(LedgerEntryEntity.from(reversal));
        return reversal;
    }

    private Ledger loadLedger(UUID accountId) {
        List<LedgerEntry> entries = repository.findByAccountId(accountId).stream()
                .map(entity -> entity.toDomain())
                .toList();
        return new Ledger(entries);
    }
}