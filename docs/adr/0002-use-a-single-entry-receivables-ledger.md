# 2. Use a single-entry receivables ledger

Date: 2026-12-04

## Status

Accepted

## Context

The platform must show what each customer owes at any moment, and how that amount came about: bills, payments, interest, penalties and corrections.

The platform does not hold the company's money. The bank accounts and the general ledger (cash, revenue, liabilities) live in the company's finance system, which uses double-entry bookkeeping. Payments reach the platform as a daily payment file from that side, and the platform never moves money itself.

So the platform is a receivables subledger: it keeps the detail behind one line of the general ledger, "amounts customers owe". The learning plan first described the ledger as double entry. This record explains why it is not.

Errors must be correctable without losing history, and a balance must be answerable for any past date, because interest and disputes depend on what was owed on a given day.

## Decision

Each customer account has a single-entry ledger: one signed amount per entry. A positive amount increases what the customer owes (a bill, interest, a penalty). A negative amount reduces it (a payment).

Entries are append-only. An entry is never updated or deleted.

Every entry has a type (bill, payment, interest, penalty), so balances and reports can be split by type.

Every entry has two dates. The recorded time is when the platform wrote it down. The value date is when it takes effect, and it is the date balances are computed by.

A balance is never stored. It is computed as the sum of the account's entries, optionally only those with a value date on or before a given day.

A mistake is corrected by a reversal (storno): a new entry with the same account, type and value date, the opposite amount, and a reference to the entry it cancels. An entry can be reversed only once.

## Alternatives considered

**Double-entry bookkeeping inside the platform.** Every transaction would be written as at least two lines that sum to zero, for example "bank +100, customer receivables −100". This gives a built-in arithmetic check, and it is the right model wherever money moves between the company's own accounts. We rejected it here because the platform does not own those accounts. The finance system already keeps them, so the platform would duplicate it, store about twice as many rows, and need accounting rules that belong elsewhere.

**A balance column updated in place.** It is the fastest to read. We rejected it because it loses the history: the platform could not explain a balance, answer for a past date, or correct a mistake without overwriting data. A stored balance may be added later as a cache, but the entries stay the source of truth.

## Consequences

Good:

- The model matches the questions the platform answers: what a customer owes, why, and as of when.
- History is complete. Every correction is visible as a reversal next to the entry it cancels.
- A balance for any past date comes from the same entries, with no snapshots.

Bad:

- There is no built-in check that every amount has a matching counterpart. The checks double entry would give must be added explicitly:
  - The total of the payments applied from a payment file, plus the payments that could not be matched, must equal the file's total. Unmatched payments are kept aside for someone to resolve, never dropped.
  - A move between two accounts, such as a payment applied to the wrong customer, is written as two entries in one database transaction, so it can never be half done.
  - Daily totals by entry type are reported to the finance system, so the platform's total receivables can be reconciled with the general ledger.
- Computing a balance reads every entry of the account. If that becomes slow, a cached balance or periodic snapshots will be added, recorded in a new ADR.
