package dev.billing.ledger;

public class EntryNotFoundException extends IllegalArgumentException {
    public EntryNotFoundException(String message) {
        super(message);
    }
}