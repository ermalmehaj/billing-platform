package dev.billing.ledger;

public class EntryAlreadyReversedException extends IllegalStateException {
    public EntryAlreadyReversedException(String message) {
        super(message);
    }
}