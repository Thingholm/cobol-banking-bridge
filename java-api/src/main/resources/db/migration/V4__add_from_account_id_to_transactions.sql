ALTER TABLE transactions
ADD COLUMN related_account_id UUID REFERENCES accounts(id);

CREATE INDEX idx_transactions_related_account_id ON transactions(related_account_id);