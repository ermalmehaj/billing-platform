package dev.billing.ledger;

import static org.assertj.core.api.Assertions.assertThat;

import dev.billing.TestcontainersConfiguration;
import dev.billing.money.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LedgerEntryRepositoryTest {

    @Autowired
    LedgerEntryRepository repository;

    @Test
    void savedEntryCanBeReadBackByAccount() {
        UUID accountId = UUID.randomUUID();
        LedgerEntry bill = new LedgerEntry(
                UUID.randomUUID(),
                accountId,
                Instant.parse("2026-12-01T09:00:00Z"),
                LocalDate.of(2026, 12, 1),
                new Money(new BigDecimal("100.00"), Currency.getInstance("EUR")),
                EntryType.BILL,
                null);

        repository.save(LedgerEntryEntity.from(bill));

        List<LedgerEntry> found = repository.findByAccountId(accountId).stream()
                .map(entity -> entity.toDomain())
                .toList();
        assertThat(found).containsExactly(bill);
    }
}