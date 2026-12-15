package dev.billing.ledger;

import dev.billing.money.Money;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/accounts/{accountId}/balance")
    public Money balance(@PathVariable UUID accountId) {
        return ledgerService.balanceOf(accountId);
    }

    @PostMapping("/accounts/{accountId}/entries")
    @ResponseStatus(HttpStatus.CREATED)
    public LedgerEntry post(@PathVariable UUID accountId, @Valid @RequestBody PostEntryRequest request) {
        return ledgerService.post(accountId, request.valueDate(), request.amount(), request.type());
    }

    @PostMapping("/accounts/{accountId}/entries/{entryId}/reversal")
    @ResponseStatus(HttpStatus.CREATED)
    public LedgerEntry reverse(@PathVariable UUID accountId, @PathVariable UUID entryId) {
        return ledgerService.reverse(accountId, entryId);
    }
}