package dev.billing.ledger;

import dev.billing.money.Money;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PostEntryRequest(
        @NotNull LocalDate valueDate,
        @NotNull Money amount,
        @NotNull EntryType type) {
}