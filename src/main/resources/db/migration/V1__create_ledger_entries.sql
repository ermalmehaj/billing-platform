CREATE TABLE ledger_entries (
    id          uuid           PRIMARY KEY,
    account_id  uuid           NOT NULL,
    recorded_at timestamptz    NOT NULL,
    value_date  date           NOT NULL,
    amount      numeric(10, 2) NOT NULL,
    currency    varchar(3)     NOT NULL,
    type        varchar(20)    NOT NULL CHECK (type IN ('BILL', 'PAYMENT', 'INTEREST', 'PENALTY')),
    -- a storno points at the entry it cancels; UNIQUE allows only one storno per entry
    reverses    uuid           UNIQUE REFERENCES ledger_entries (id)
);

-- balances are always computed per account
CREATE INDEX ledger_entries_account_id_idx ON ledger_entries (account_id);