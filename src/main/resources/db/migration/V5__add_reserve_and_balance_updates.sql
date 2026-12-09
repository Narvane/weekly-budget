ALTER TABLE budget ADD COLUMN reserve_amount DECIMAL(14, 2) NOT NULL DEFAULT 0;
ALTER TABLE budget ADD CONSTRAINT ck_budget_reserve_non_negative CHECK (reserve_amount >= 0);

CREATE TABLE account_balance_update (
    id UUID PRIMARY KEY,
    budget_id UUID NOT NULL REFERENCES budget(id) ON DELETE CASCADE,
    effective_on DATE NOT NULL,
    balance DECIMAL(14, 2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_balance_update_non_negative CHECK (balance >= 0)
);
CREATE INDEX idx_balance_update_budget_date ON account_balance_update(budget_id, effective_on);
