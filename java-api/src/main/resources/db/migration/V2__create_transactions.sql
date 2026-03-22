CREATE TABLE transactions (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id  UUID            NOT NULL REFERENCES accounts(id),
    type        VARCHAR(10)     NOT NULL CHECK (type IN ('CREDIT', 'DEBIT')),
    amount      NUMERIC(13,2)   NOT NULL CHECK (amount > 0),
    description VARCHAR(20),
    status      VARCHAR(20)     NOT NULL DEFAULT 'OK',
    occurred_at TIMESTAMP       NOT NULL DEFAULT now()
);

CREATE INDEX idx_transactions_account_id ON transactions(account_id);